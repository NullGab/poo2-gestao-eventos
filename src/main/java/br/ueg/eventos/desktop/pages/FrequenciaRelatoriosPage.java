package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.AtividadeResumoDTO;
import br.ueg.eventos.application.dto.RegistroManualDTO;
import br.ueg.eventos.application.dto.RegistroQRCodeDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FrequenciaRelatoriosPage {

    public static class LinhaFrequencia {
        private final String participante;
        private final String registros;
        private final String situacao;

        public LinhaFrequencia(String participante, String registros, String situacao) {
            this.participante = participante;
            this.registros = registros;
            this.situacao = situacao;
        }

        public String getParticipante() { return participante; }
        public String getRegistros() { return registros; }
        public String getSituacao() { return situacao; }
    }

    private final AppContext context;
    private final ObservableList<LinhaFrequencia> itensRelatorioFreq = FXCollections.observableArrayList();
    private final ComboBox<AtividadeResumoDTO> cbAtividade = new ComboBox<>();
    private final ComboBox<UsuarioResponseDTO> cbParticipante = new ComboBox<>();
    private Process processoCameraAtivo;

    public FrequenciaRelatoriosPage(AppContext context) {
        this.context = context;
    }

    public void sincronizarListasLocais() {
        if (!context.getListaAtividadesDoEvento().isEmpty() && cbAtividade.getValue() == null) {
            cbAtividade.getSelectionModel().selectFirst();
        }
        if (!context.getListaUsuariosGlobal().isEmpty() && cbParticipante.getValue() == null) {
            cbParticipante.getSelectionModel().selectFirst();
        }
    }

    public Node build() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(24, 28, 24, 28));

        HBox mainGrid = new HBox(20);
        VBox.setVgrow(mainGrid, Priority.ALWAYS);

        VBox leftCol = new VBox(16);
        leftCol.setPrefWidth(430);
        leftCol.setMinWidth(410);

        VBox cardCheckin = UiComponents.criarCard(
                "Credenciamento, Presença & Leitor QR",
                "Selecione a atividade e o participante na lista ou utilize o Leitor Óptico USB / Webcam."
        );

        cbAtividade.setPromptText("Selecione a atividade...");
        VBox boxBuscaAtividade = UiComponents.criarSeletorComBusca(
                "Filtrar atividade por título ou sala...",
                context.getListaAtividadesDoEvento(),
                cbAtividade,
                a -> a.getTitulo() + " (" + a.getLocal() + ")"
        );

        cbParticipante.setPromptText("Selecione o participante pelo nome...");
        VBox boxBuscaParticipante = UiComponents.criarSeletorComBusca(
                "Filtrar participante por nome ou e-mail...",
                context.getListaUsuariosGlobal(),
                cbParticipante,
                u -> u.getNome() + " — " + u.getEmail()
        );

        TextField txtScannerQr = new TextField();
        txtScannerQr.setPromptText("Opcional: aponte o leitor USB aqui p/ leitura direta...");

        CheckBox chkModoScannerUsb = new CheckBox("Modo Leitor Físico USB Contínuo (Auto-Enter)");
        chkModoScannerUsb.setSelected(true);
        chkModoScannerUsb.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a;");

        TextArea areaJson = new TextArea();
        areaJson.setEditable(false);
        areaJson.setPrefRowCount(6);
        areaJson.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");

        Runnable executarLeituraQrCode = () -> {
            String rawScan = txtScannerQr.getText().trim();
            AtividadeResumoDTO ativSel = cbAtividade.getValue();
            UsuarioResponseDTO partSel = cbParticipante.getValue();

            String ativId = ativSel != null ? ativSel.getId() : "";
            String partId = !rawScan.isEmpty() ? rawScan : (partSel != null ? partSel.getId() : "");

            if (rawScan.contains(";")) {
                String[] partes = rawScan.split(";", 2);
                partId = partes[0].trim();
                ativId = partes[1].trim();
            } else if (rawScan.contains(":")) {
                String[] partes = rawScan.split(":", 2);
                partId = partes[0].trim();
                ativId = partes[1].trim();
            }

            if (ativId.isEmpty() || partId.isEmpty()) {
                context.notificarErro("Selecione a Atividade e o Participante (ou leia o QR Code).");
                return;
            }

            try {
                RegistroQRCodeDTO dto = new RegistroQRCodeDTO();
                dto.setParticipanteId(partId);
                dto.setAtividadeId(ativId);

                String resp = context.getApi().post("/api/frequencia/qrcode", dto);
                areaJson.setText(context.getApi().formatarJsonBonito(resp));
                context.notificarSucesso("Presença via QR Code confirmada!");

                if (chkModoScannerUsb.isSelected() && !rawScan.isEmpty()) {
                    txtScannerQr.clear();
                    txtScannerQr.requestFocus();
                }
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        };

        txtScannerQr.setOnAction(e -> executarLeituraQrCode.run());

        Button btnCheckinManual = UiComponents.botaoSucesso("Lançar Presença Manual p/ Selecionado");
        btnCheckinManual.setMaxWidth(Double.MAX_VALUE);

        Button btnCheckinQr = UiComponents.botaoPrimario("Registrar Presença via QR Code");
        btnCheckinQr.setMaxWidth(Double.MAX_VALUE);
        btnCheckinQr.setOnAction(e -> executarLeituraQrCode.run());

        Button btnAbrirWebcam = UiComponents.botaoSecundario("Abrir Câmera do Computador p/ Ler QR Code");
        btnAbrirWebcam.setMaxWidth(Double.MAX_VALUE);

        Button btnVerificarSituacao = UiComponents.botaoSecundario("Consultar Situação do Participante Selecionado");
        btnVerificarSituacao.setMaxWidth(Double.MAX_VALUE);

        Label lblBadgeSituacao = new Label("Pronto para leitura...");
        lblBadgeSituacao.setMaxWidth(Double.MAX_VALUE);
        lblBadgeSituacao.setAlignment(Pos.CENTER);
        lblBadgeSituacao.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-padding: 10; -fx-background-radius: 8; -fx-font-weight: bold;");

        btnAbrirWebcam.setOnAction(e -> {
            if (cbAtividade.getValue() == null) {
                context.notificarErro("Selecione primeiro a Atividade na lista antes de abrir a câmera.");
                return;
            }
            if (processoCameraAtivo != null && processoCameraAtivo.isAlive()) {
                processoCameraAtivo.destroyForcibly();
                lblBadgeSituacao.setText("Câmera encerrada.");
                return;
            }
            lblBadgeSituacao.setText("Câmera ativa: aponte o QR Code para a webcam...");
            lblBadgeSituacao.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-padding: 10; -fx-background-radius: 8; -fx-font-weight: bold;");

            Thread camThread = new Thread(() -> {
                try {
                    ProcessBuilder pb = new ProcessBuilder("zbarcam", "--raw", "--oneshot", "--nodisplay");
                    processoCameraAtivo = pb.start();
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(processoCameraAtivo.getInputStream(), StandardCharsets.UTF_8))) {
                        String codigoLido = reader.readLine();
                        if (codigoLido != null && !codigoLido.isBlank()) {
                            String finalCodigo = codigoLido.trim();
                            Platform.runLater(() -> {
                                txtScannerQr.setText(finalCodigo);
                                lblBadgeSituacao.setText("QR Code capturado pela câmera: " + finalCodigo);
                                executarLeituraQrCode.run();
                            });
                        }
                    }
                } catch (Exception ex) {
                    Platform.runLater(() -> context.notificarErro(
                            "Para usar a webcam no Linux, instale 'zbar' (nix-shell -p zbar) ou selecione o participante na lista acima."));
                }
            });
            camThread.setDaemon(true);
            camThread.start();
        });

        cardCheckin.getChildren().addAll(
                UiComponents.campoComRotulo("1. Selecionar Atividade do Evento", boxBuscaAtividade),
                UiComponents.campoComRotulo("2. Selecionar Participante pelo Nome", boxBuscaParticipante),
                btnCheckinManual,
                btnVerificarSituacao,
                new Separator(),
                UiComponents.campoComRotulo("Leitura Direta por Scanner QR USB / Webcam", txtScannerQr),
                chkModoScannerUsb,
                btnCheckinQr,
                btnAbrirWebcam,
                lblBadgeSituacao
        );

        leftCol.getChildren().add(cardCheckin);

        VBox cardRelatorios = UiComponents.criarCard(
                "Auditoria e Relatórios Oficiais",
                "Visualize a lista de presença consolidada da atividade selecionada."
        );
        HBox.setHgrow(cardRelatorios, Priority.ALWAYS);

        HBox barraBotoesRel = new HBox(10);
        Button btnGerarRelFreq = UiComponents.botaoPrimario("Gerar Relatório da Atividade Selecionada");
        Button btnExportarRelInsc = UiComponents.botaoSecundario("Exportar JSON de Inscritos do Evento");
        barraBotoesRel.getChildren().addAll(btnGerarRelFreq, btnExportarRelInsc);

        TableView<LinhaFrequencia> tabelaFreq = new TableView<>(itensRelatorioFreq);
        tabelaFreq.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabelaFreq, Priority.ALWAYS);

        TableColumn<LinhaFrequencia, String> colPart = new TableColumn<>("Participante");
        colPart.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getParticipante()));

        TableColumn<LinhaFrequencia, String> colQtd = new TableColumn<>("Registros / Detalhes");
        colQtd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRegistros()));

        TableColumn<LinhaFrequencia, String> colPres = new TableColumn<>("Situação Final na Atividade");
        colPres.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSituacao()));

        tabelaFreq.getColumns().add(colPart);
        tabelaFreq.getColumns().add(colQtd);
        tabelaFreq.getColumns().add(colPres);

        cardRelatorios.getChildren().addAll(
                barraBotoesRel,
                tabelaFreq,
                UiComponents.campoComRotulo("Inspetor de Dados Brutos (JSON)", areaJson)
        );

        btnCheckinManual.setOnAction(e -> {
            AtividadeResumoDTO ativSel = cbAtividade.getValue();
            UsuarioResponseDTO partSel = cbParticipante.getValue();
            if (ativSel == null || partSel == null) {
                context.notificarErro("Selecione a Atividade e o Participante nas listas.");
                return;
            }
            try {
                String respId = context.getOrganizadorLogado() != null ? context.getOrganizadorLogado().getId() : "ORGANIZADOR";
                RegistroManualDTO dto = new RegistroManualDTO();
                dto.setParticipanteId(partSel.getId());
                dto.setAtividadeId(ativSel.getId());
                dto.setResponsavelId(respId);

                String resp = context.getApi().post("/api/frequencia/manual", dto);
                areaJson.setText(context.getApi().formatarJsonBonito(resp));
                context.notificarSucesso("Presença manual lançada para " + partSel.getNome() + "!");
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        btnVerificarSituacao.setOnAction(e -> {
            AtividadeResumoDTO ativSel = cbAtividade.getValue();
            UsuarioResponseDTO partSel = cbParticipante.getValue();
            if (ativSel == null || partSel == null) {
                context.notificarErro("Selecione a Atividade e o Participante nas listas.");
                return;
            }
            try {
                String json = context.getApi().get("/api/frequencia/situacao?participanteId=" + partSel.getId() + "&atividadeId=" + ativSel.getId());
                Map<?, ?> sit = context.getApi().fromJson(json, Map.class);
                areaJson.setText(context.getApi().formatarJsonBonito(json));

                Object valorPres = sit.get("presente");
                boolean presente = valorPres != null && Boolean.parseBoolean(String.valueOf(valorPres));
                if (presente) {
                    lblBadgeSituacao.setText("PARTICIPANTE PRESENTE: " + partSel.getNome());
                    lblBadgeSituacao.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-padding: 10; -fx-background-radius: 8; -fx-font-weight: bold;");
                } else {
                    lblBadgeSituacao.setText("FREQUÊNCIA PENDENTE / AUSENTE: " + partSel.getNome());
                    lblBadgeSituacao.setStyle("-fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-padding: 10; -fx-background-radius: 8; -fx-font-weight: bold;");
                }
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        btnGerarRelFreq.setOnAction(e -> {
            AtividadeResumoDTO ativSel = cbAtividade.getValue();
            if (ativSel == null) {
                context.notificarErro("Selecione uma Atividade na lista primeiro.");
                return;
            }
            try {
                // Mapa auxiliar para exibir Nome + Email na tabela em vez de apenas o UUID
                Map<String, String> mapaNomes = new HashMap<>();
                for (UsuarioResponseDTO u : context.getListaUsuariosGlobal()) {
                    mapaNomes.put(u.getId(), u.getNome() + " (" + u.getEmail() + ")");
                }

                String json = context.getApi().get("/api/relatorios/frequencia/" + ativSel.getId());
                var listaRelatorio = context.getApi().fromJsonMapList(json);

                var convertidos = new ArrayList<LinhaFrequencia>();
                for (var row : listaRelatorio) {
                    Object partObj = row.getOrDefault("participante", row.getOrDefault("participanteId", "-"));
                    String partIdStr = String.valueOf(partObj);
                    String nomeLegivel = mapaNomes.getOrDefault(partIdStr, partIdStr);

                    Object qtdObj = row.getOrDefault("quantidadeRegistros", row.getOrDefault("totalRegistros", "-"));
                    Object rawSit = row.getOrDefault("presente", row.getOrDefault("situacao", false));
                    boolean pres = Boolean.parseBoolean(String.valueOf(rawSit)) || "PRESENTE".equalsIgnoreCase(String.valueOf(rawSit));

                    convertidos.add(new LinhaFrequencia(
                            nomeLegivel,
                            String.valueOf(qtdObj),
                            pres ? "PRESENTE (Apto p/ Certificado)" : "AUSENTE / INSUFICIENTE"
                    ));
                }

                itensRelatorioFreq.setAll(convertidos);
                areaJson.setText(context.getApi().formatarJsonBonito(json));
                context.notificarSucesso("Relatório de frequência gerado para \"" + ativSel.getTitulo() + "\".");
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        btnExportarRelInsc.setOnAction(e -> {
            if (context.getEventoAtivo() == null) {
                context.notificarErro("Selecione um Evento Ativo no topo da janela.");
                return;
            }
            try {
                String json = context.getApi().get("/api/relatorios/inscritos/" + context.getEventoAtivo().getId());
                areaJson.setText(context.getApi().formatarJsonBonito(json));
                context.notificarSucesso("Relatório geral de inscritos exportado no inspetor JSON.");
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        mainGrid.getChildren().addAll(leftCol, cardRelatorios);
        page.getChildren().add(mainGrid);
        return page;
    }
}
