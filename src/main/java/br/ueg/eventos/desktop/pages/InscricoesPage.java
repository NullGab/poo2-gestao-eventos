package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class InscricoesPage {

    public static class LinhaInscrito {
        private final String inscricaoId;
        private final String participanteId;
        private final String nome;
        private final String email;
        private final String situacao;

        public LinhaInscrito(String inscricaoId, String participanteId, String nome, String email, String situacao) {
            this.inscricaoId = inscricaoId;
            this.participanteId = participanteId;
            this.nome = nome;
            this.email = email;
            this.situacao = situacao;
        }

        public String getInscricaoId() { return inscricaoId; }
        public String getParticipanteId() { return participanteId; }
        public String getNome() { return nome; }
        public String getEmail() { return email; }
        public String getSituacao() { return situacao; }
    }

    private final AppContext context;
    private final ObservableList<LinhaInscrito> dadosOriginais = FXCollections.observableArrayList();
    private final FilteredList<LinhaInscrito> dadosFiltrados = new FilteredList<>(dadosOriginais, p -> true);

    private final Label kpiTotalInscritos = new Label("0");
    private final Label kpiConfirmados = new Label("0");
    private final Label kpiPendentes = new Label("0");
    private final Label kpiCancelados = new Label("0");

    public InscricoesPage(AppContext context) {
        this.context = context;
    }

    public Node build() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(24, 28, 24, 28));

        HBox kpiRow = new HBox(16);
        kpiRow.getChildren().addAll(
                UiComponents.criarKpiCard("Total de Inscritos (Site)", kpiTotalInscritos, "#2563eb"),
                UiComponents.criarKpiCard("Inscrições Confirmadas", kpiConfirmados, "#059669"),
                UiComponents.criarKpiCard("Aguardando Confirmação", kpiPendentes, "#d97706"),
                UiComponents.criarKpiCard("Inscrições Canceladas", kpiCancelados, "#dc2626")
        );

        VBox cardTabela = UiComponents.criarCard(
                "Moderação de Participantes Inscritos pelo Portal Web",
                "As inscrições são realizadas pelos participantes exclusivamente no site. Utilize esta página para deferir (confirmar) ou cancelar inscrições."
        );
        VBox.setVgrow(cardTabela, Priority.ALWAYS);

        HBox barraTopo = new HBox(12);
        barraTopo.setAlignment(Pos.CENTER_LEFT);

        TextField txtFiltro = new TextField();
        txtFiltro.setPromptText("🔍 Filtrar por nome, e-mail ou situação (CONFIRMADA, PENDENTE)...");
        HBox.setHgrow(txtFiltro, Priority.ALWAYS);

        txtFiltro.textProperty().addListener((obs, oldV, filtro) -> {
            String termo = filtro == null ? "" : filtro.toLowerCase().trim();
            dadosFiltrados.setPredicate(item -> {
                if (termo.isEmpty()) return true;
                return item.getNome().toLowerCase().contains(termo)
                        || item.getEmail().toLowerCase().contains(termo)
                        || item.getSituacao().toLowerCase().contains(termo);
            });
        });

        Button btnSincronizar = UiComponents.botaoPrimario("↻ Carregar Inscritos do Evento Ativo");
        barraTopo.getChildren().addAll(txtFiltro, btnSincronizar);

        TableView<LinhaInscrito> tabela = new TableView<>(dadosFiltrados);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<LinhaInscrito, String> colNome = new TableColumn<>("Nome do Participante");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));

        TableColumn<LinhaInscrito, String> colEmail = new TableColumn<>("E-mail");
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<LinhaInscrito, String> colPartId = new TableColumn<>("ID do Participante (p/ Presença)");
        colPartId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getParticipanteId()));

        TableColumn<LinhaInscrito, String> colSituacao = new TableColumn<>("Situação Atual");
        colSituacao.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSituacao()));
        colSituacao.setMaxWidth(150);

        TableColumn<LinhaInscrito, Void> colAcoes = new TableColumn<>("Ações de Moderação");
        colAcoes.setMinWidth(230);
        colAcoes.setMaxWidth(250);
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnConf = UiComponents.botaoSucesso("Confirmar");
            private final Button btnCanc = UiComponents.botaoPerigo("Cancelar");
            private final HBox pane = new HBox(8, btnConf, btnCanc);

            {
                pane.setAlignment(Pos.CENTER);
                btnConf.setStyle("-fx-padding: 5 10 5 10; -fx-font-size: 11.5px;");
                btnCanc.setStyle("-fx-padding: 5 10 5 10; -fx-font-size: 11.5px;");

                btnConf.setOnAction(e -> {
                    LinhaInscrito item = getTableView().getItems().get(getIndex());
                    moderarInscricao(item.getInscricaoId(), true);
                });

                btnCanc.setOnAction(e -> {
                    LinhaInscrito item = getTableView().getItems().get(getIndex());
                    moderarInscricao(item.getInscricaoId(), false);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        tabela.getColumns().add(colNome);
        tabela.getColumns().add(colEmail);
        tabela.getColumns().add(colPartId);
        tabela.getColumns().add(colSituacao);
        tabela.getColumns().add(colAcoes);

        btnSincronizar.setOnAction(e -> carregarInscritosDoEventoAtivo());
        context.eventoAtivoProperty().addListener((obs, o, n) -> carregarInscritosDoEventoAtivo());

        cardTabela.getChildren().addAll(barraTopo, tabela);
        page.getChildren().addAll(kpiRow, cardTabela);

        carregarInscritosDoEventoAtivo();
        return page;
    }

    private void moderarInscricao(String idInscricao, boolean confirmar) {
        try {
            String acao = confirmar ? "confirmar" : "cancelar";
            context.getApi().put("/api/inscricoes/" + idInscricao + "/" + acao, null);
            context.notificarSucesso("Inscrição " + (confirmar ? "CONFIRMADA" : "CANCELADA") + " com sucesso!");
            carregarInscritosDoEventoAtivo();
        } catch (Exception ex) {
            context.notificarErro(ex.getMessage());
        }
    }

    public void carregarInscritosDoEventoAtivo() {
        EventoResumoDTO ev = context.getEventoAtivo();
        if (ev == null) {
            dadosOriginais.clear();
            atualizarKpis();
            return;
        }
        try {
            String json = context.getApi().get("/api/relatorios/inscritos/" + ev.getId());
            Map<?, ?> relatorio = context.getApi().fromJson(json, Map.class);
            Object rawInscritos = relatorio.get("inscritos");
            List<LinhaInscrito> convertidos = new ArrayList<>();
            if (rawInscritos instanceof List<?> lista) {
                for (Object item : lista) {
                    if (item instanceof Map<?, ?> m) {
                        Object idInsc = m.get("inscricaoId");
                        Object idPart = m.get("participanteId");
                        Object nome = m.get("nome");
                        Object email = m.get("email");
                        Object sit = m.get("situacao");
                        convertidos.add(new LinhaInscrito(
                                idInsc != null ? String.valueOf(idInsc) : "",
                                idPart != null ? String.valueOf(idPart) : "",
                                nome != null ? String.valueOf(nome) : "",
                                email != null ? String.valueOf(email) : "",
                                sit != null ? String.valueOf(sit) : ""
                        ));
                    }
                }
            }
            dadosOriginais.setAll(convertidos);
            atualizarKpis();
        } catch (Exception ex) {
            context.notificarErro("Erro ao carregar inscritos: " + ex.getMessage());
        }
    }

    private void atualizarKpis() {
        kpiTotalInscritos.setText(String.valueOf(dadosOriginais.size()));
        long conf = dadosOriginais.stream().filter(i -> "CONFIRMADA".equalsIgnoreCase(i.getSituacao())).count();
        long pend = dadosOriginais.stream().filter(i -> "PENDENTE".equalsIgnoreCase(i.getSituacao())).count();
        long canc = dadosOriginais.stream().filter(i -> "CANCELADA".equalsIgnoreCase(i.getSituacao())).count();

        kpiConfirmados.setText(String.valueOf(conf));
        kpiPendentes.setText(String.valueOf(pend));
        kpiCancelados.setText(String.valueOf(canc));
    }
}
