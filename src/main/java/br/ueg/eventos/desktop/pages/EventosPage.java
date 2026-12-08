package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.EventoDTO;
import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.PublicarEventoDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import br.ueg.eventos.domain.model.ModalidadeEvento;
import br.ueg.eventos.domain.model.TipoEvento;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EventosPage {

    private final AppContext context;
    private final Label kpiTotalEventos = new Label("0");
    private final Label kpiPresenciais = new Label("0");
    private final Label kpiEventoAtivoNome = new Label("Nenhum selecionado");

    private static final DateTimeFormatter FMT_OUT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public EventosPage(AppContext context) {
        this.context = context;
    }

    public Node build() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(20, 28, 36, 28));
        page.setMinHeight(Region.USE_PREF_SIZE);

        HBox kpiRow = new HBox(16);
        kpiEventoAtivoNome.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1d4ed8;");
        kpiRow.getChildren().addAll(
                UiComponents.criarKpiCard("Total de Eventos no Sistema", kpiTotalEventos, "#2563eb"),
                UiComponents.criarKpiCard("Eventos Presenciais / Híbridos", kpiPresenciais, "#059669"),
                UiComponents.criarKpiCard("Evento Ativo em Gerenciamento", kpiEventoAtivoNome, "#7c3aed")
        );

        context.eventoAtivoProperty().addListener((obs, oldV, newV) -> {
            kpiEventoAtivoNome.setText(newV != null ? newV.getTitulo() : "Nenhum selecionado");
        });

        HBox mainRow = new HBox(20);
        VBox.setVgrow(mainRow, Priority.ALWAYS);

        VBox cardTabela = UiComponents.criarCard(
                "Catálogo de Eventos Acadêmicos",
                "Selecione um evento na tabela para defini-lo como o Evento Ativo em todas as demais páginas do sistema."
        );
        HBox.setHgrow(cardTabela, Priority.ALWAYS);

        TableView<EventoResumoDTO> tabela = new TableView<>(context.getListaEventosGlobal());
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setMinHeight(320);
        tabela.setPrefHeight(420);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<EventoResumoDTO, String> colTit = new TableColumn<>("Título do Evento");
        colTit.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));

        TableColumn<EventoResumoDTO, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colTipo.setMaxWidth(130);

        TableColumn<EventoResumoDTO, String> colMod = new TableColumn<>("Modalidade");
        colMod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getModalidade()));
        colMod.setMaxWidth(120);

        TableColumn<EventoResumoDTO, String> colLocal = new TableColumn<>("Campus / Endereço");
        colLocal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEndereco()));

        TableColumn<EventoResumoDTO, String> colPeriodo = new TableColumn<>("Período");
        colPeriodo.setCellValueFactory(d -> {
            ZonedDateTime ini = d.getValue().getDataInicio();
            ZonedDateTime fim = d.getValue().getDataFim();
            String sIni = ini != null ? ini.format(FMT_OUT) : "";
            String sFim = fim != null ? fim.format(FMT_OUT) : "";
            return new SimpleStringProperty(sIni + " até " + sFim);
        });

        TableColumn<EventoResumoDTO, String> colOrg = new TableColumn<>("Organizador");
        colOrg.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCriador()));

        tabela.getColumns().add(colTit);
        tabela.getColumns().add(colTipo);
        tabela.getColumns().add(colMod);
        tabela.getColumns().add(colLocal);
        tabela.getColumns().add(colPeriodo);
        tabela.getColumns().add(colOrg);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                context.setEventoAtivo(newV);
            }
        });

        HBox barraAcoesTabela = new HBox(12);
        barraAcoesTabela.setAlignment(Pos.CENTER_LEFT);
        Button btnRecarregar = UiComponents.botaoSecundario("Atualizar Catálogo");
        Button btnPublicar = UiComponents.botaoSucesso("Publicar Evento Selecionado no Portal Web");
        barraAcoesTabela.getChildren().addAll(btnRecarregar, btnPublicar);

        cardTabela.getChildren().addAll(tabela, barraAcoesTabela);

        VBox cardNovo = UiComponents.criarCard(
                "Cadastrar Novo Evento",
                "Selecione as datas no calendário e o horário de início e término."
        );
        cardNovo.setPrefWidth(390);
        cardNovo.setMinWidth(370);
        cardNovo.setMinHeight(Region.USE_PREF_SIZE);

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Ex: X Simpósio de Sistemas de Informação");

        TextArea txtDescricao = new TextArea();
        txtDescricao.setPromptText("Objetivos, público-alvo e temática central...");
        txtDescricao.setPrefRowCount(3);

        ComboBox<TipoEvento> cbTipo = new ComboBox<>(FXCollections.observableArrayList(TipoEvento.values()));
        cbTipo.getSelectionModel().selectFirst();

        ComboBox<ModalidadeEvento> cbModalidade = new ComboBox<>(FXCollections.observableArrayList(ModalidadeEvento.values()));
        cbModalidade.getSelectionModel().selectFirst();

        TextField txtEndereco = new TextField("UEG - Câmpus Central / Auditório");

        UiComponents.SeletorDataHora seletorInicio = new UiComponents.SeletorDataHora(LocalDate.now().plusDays(7), 8, 0);
        UiComponents.SeletorDataHora seletorFim = new UiComponents.SeletorDataHora(LocalDate.now().plusDays(9), 18, 0);

        HBox rowEnums = new HBox(10,
                UiComponents.campoComRotulo("Tipo de Evento", cbTipo),
                UiComponents.campoComRotulo("Modalidade", cbModalidade)
        );
        HBox.setHgrow(rowEnums.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(rowEnums.getChildren().get(1), Priority.ALWAYS);

        Button btnCriar = UiComponents.botaoPrimario("+ Criar Evento Acadêmico");
        btnCriar.setMaxWidth(Double.MAX_VALUE);

        cardNovo.getChildren().addAll(
                UiComponents.campoComRotulo("Título Oficial do Evento", txtTitulo),
                UiComponents.campoComRotulo("Descrição Institucional", txtDescricao),
                rowEnums,
                UiComponents.campoComRotulo("Endereço / Local Geral", txtEndereco),
                UiComponents.campoComRotulo("Data e Hora de Início", seletorInicio),
                UiComponents.campoComRotulo("Data e Hora de Término", seletorFim),
                new Separator(),
                btnCriar
        );

        btnRecarregar.setOnAction(e -> recarregarEventos());

        btnCriar.setOnAction(e -> {
            try {
                if (context.getOrganizadorLogado() == null) {
                    throw new IllegalStateException("Nenhum organizador autenticado na sessão.");
                }
                EventoDTO dto = new EventoDTO(
                        context.getOrganizadorLogado().getId(),
                        txtTitulo.getText().trim(),
                        txtDescricao.getText().trim(),
                        cbTipo.getValue(),
                        cbModalidade.getValue(),
                        txtEndereco.getText().trim(),
                        seletorInicio.getZonedDateTime(),
                        seletorFim.getZonedDateTime()
                );
                context.getApi().post("/api/eventos", dto);
                context.notificarSucesso("Evento \"" + txtTitulo.getText().trim() + "\" criado com sucesso!");
                txtTitulo.clear();
                txtDescricao.clear();
                recarregarEventos();
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        btnPublicar.setOnAction(e -> {
            EventoResumoDTO alvo = context.getEventoAtivo();
            if (alvo == null) {
                context.notificarErro("Clique em um evento na tabela antes de publicar.");
                return;
            }
            try {
                PublicarEventoDTO dto = new PublicarEventoDTO();
                dto.setIdOrganizador(context.getOrganizadorLogado().getId());
                context.getApi().put("/api/eventos/" + alvo.getId() + "/publicar", dto);
                context.notificarSucesso("Evento \"" + alvo.getTitulo() + "\" publicado oficialmente para inscrições!");
                recarregarEventos();
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        mainRow.getChildren().addAll(cardTabela, cardNovo);
        page.getChildren().addAll(kpiRow, mainRow);

        recarregarEventos();
        return page;
    }

    public void recarregarEventos() {
        try {
            String json = context.getApi().get("/api/eventos");
            List<EventoResumoDTO> lista = context.getApi().fromJsonList(json, EventoResumoDTO.class);
            context.getListaEventosGlobal().setAll(lista);

            kpiTotalEventos.setText(String.valueOf(lista.size()));
            long pres = lista.stream().filter(e -> !"ONLINE".equalsIgnoreCase(e.getModalidade())).count();
            kpiPresenciais.setText(String.valueOf(pres));

            if (context.getEventoAtivo() == null && !lista.isEmpty()) {
                context.setEventoAtivo(lista.get(0));
            }
        } catch (Exception ex) {
            context.notificarErro("Erro ao sincronizar catálogo de eventos: " + ex.getMessage());
        }
    }
}
