package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.util.List;

public class MainShellView {

    private final AppContext context;
    private final Runnable onLogout;

    private final StackPane contentArea = new StackPane();
    private final Label lblPageTitle = new Label();
    private final Label lblPageSubtitle = new Label();

    private final HBox boxBannerToast = new HBox(12);
    private final Label lblBannerTexto = new Label();
    private final PauseTransition timerAutoDismiss = new PauseTransition(Duration.seconds(5));

    private final Label lblApiStatus = new Label("API Online");

    public MainShellView(AppContext context, Runnable onLogout) {
        this.context = context;
        this.onLogout = onLogout;
    }

    public Parent build() {
        BorderPane root = new BorderPane();

        context.recarregarUsuariosGlobal();

        EventosPage eventosPage = new EventosPage(context);
        ProgramacaoPage programacaoPage = new ProgramacaoPage(context);
        InscricoesPage inscricoesPage = new InscricoesPage(context);
        FrequenciaRelatoriosPage frequenciaPage = new FrequenciaRelatoriosPage(context);
        AprovacaoUsuariosPage aprovacaoPage = new AprovacaoUsuariosPage(context);

        Node viewEventos = eventosPage.build();
        Node viewProgramacao = programacaoPage.build();
        Node viewInscricoes = inscricoesPage.build();
        Node viewFrequencia = frequenciaPage.build();
        Node viewAprovacao = aprovacaoPage.build();

        // ==================== SIDEBAR COM ÍCONES SVG ====================
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");

        HBox brandBox = new HBox(10);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.setPadding(new Insets(4, 8, 16, 8));
        Node brandIcon = UiComponents.criarIconeSvg(UiComponents.SVG_CALENDAR, "#38bdf8", 0.9);
        Label lblLogo = new Label("SisEventos UEG");
        lblLogo.getStyleClass().add("sidebar-logo");
        Label lblBadge = new Label("PRO");
        lblBadge.getStyleClass().add("sidebar-badge");
        brandBox.getChildren().addAll(brandIcon, lblLogo, lblBadge);

        Label lblSecaoMenu = new Label("MÓDULOS DE GERENCIAMENTO");
        lblSecaoMenu.getStyleClass().add("sidebar-section-label");

        Button navEventos = criarBotaoMenu("Catálogo de Eventos", UiComponents.SVG_CALENDAR);
        Button navProgramacao = criarBotaoMenu("Locais, Atividades & Equipe", UiComponents.SVG_LOCATION);
        Button navInscricoes = criarBotaoMenu("Moderação de Inscrições", UiComponents.SVG_USERS);
        Button navFrequencia = criarBotaoMenu("Leitor QR & Relatórios", UiComponents.SVG_QRCODE);
        Button navAprovacao = criarBotaoMenu("Aprovação & Papéis", UiComponents.SVG_SHIELD);

        List<Button> botoesMenu = List.of(navEventos, navProgramacao, navInscricoes, navFrequencia, navAprovacao);

        navEventos.setOnAction(e -> navegarPara(navEventos, botoesMenu, viewEventos,
              "Catálogo & Publicação de Eventos",
              "Crie novos eventos acadêmicos com calendário integrado e gerencie a publicação."));

        navProgramacao.setOnAction(e -> {
          programacaoPage.carregarLocaisDoEventoAtivo();
          context.recarregarAtividadesDoEventoAtivo();
          context.recarregarUsuariosGlobal();
          navegarPara(navProgramacao, botoesMenu, viewProgramacao,
              "Programação: Locais, Atividades & Palestrantes",
              "Gerencie os locais vinculados ao evento, cadastre atividades e selecione palestrantes pelo nome.");
        });

        navInscricoes.setOnAction(e -> {
          inscricoesPage.carregarInscritosDoEventoAtivo();
          navegarPara(navInscricoes, botoesMenu, viewInscricoes,
              "Moderação de Inscrições (Portal Web)",
              "Audite e confirme as inscrições realizadas pelos participantes através do site do evento.");
        });

        navFrequencia.setOnAction(e -> {
          context.recarregarAtividadesDoEventoAtivo();
          context.recarregarUsuariosGlobal();
          frequenciaPage.sincronizarListasLocais();
          navegarPara(navFrequencia, botoesMenu, viewFrequencia,
              "Leitor de QR Code, Frequência & Relatórios",
              "Selecione a atividade e o participante na lista ou utilize o Leitor QR USB/Webcam.");
        });

        navAprovacao.setOnAction(e -> {
          aprovacaoPage.atualizarOpcoesDePapel();
          aprovacaoPage.carregarUsuarios();
          navegarPara(navAprovacao, botoesMenu, viewAprovacao,
              "Aprovação de Contas & Designação de Papéis",
              "Aprove usuários cadastrados atribuindo papéis de nível igual ou inferior ao seu.");
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox profileBox = new VBox(6);
        profileBox.getStyleClass().add("user-profile-box");
        UsuarioResponseDTO u = context.getOrganizadorLogado();
        Label lblUserNome = new Label(u != null ? u.getNome() + " [" + u.getFuncao() + "]" : "Organizador");
        lblUserNome.setStyle("-fx-text-fill: #f8fafc; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        Label lblUserEmail = new Label(u != null ? u.getEmail() : "");
        lblUserEmail.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");

        Button btnLogout = UiComponents.botaoSecundario("Encerrar Sessão");
        btnLogout.setGraphic(UiComponents.criarIconeSvg(UiComponents.SVG_LOGOUT, "#334155", 0.75));
        btnLogout.setGraphicTextGap(8);
        btnLogout.setMaxWidth(Double.MAX_VALUE);
        btnLogout.setOnAction(e -> onLogout.run());

        profileBox.getChildren().addAll(lblUserNome, lblUserEmail, new Separator(), btnLogout);

        sidebar.getChildren().addAll(
                brandBox,
                lblSecaoMenu,
                navEventos,
                navProgramacao,
                navInscricoes,
                navFrequencia,
                navAprovacao,
                spacer,
                profileBox
        );

        // ==================== TOPBAR + BANNER ====================
        VBox topContainer = new VBox();

        HBox topbar = new HBox(20);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        lblPageTitle.getStyleClass().add("page-title");
        lblPageSubtitle.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(lblPageTitle, lblPageSubtitle);

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        HBox seletorEventoBox = new HBox(10);
        seletorEventoBox.setAlignment(Pos.CENTER_LEFT);
        Label lblEvAtivo = new Label("Evento Ativo:");
        lblEvAtivo.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        ComboBox<EventoResumoDTO> cbEventoGlobal = new ComboBox<>(context.getListaEventosGlobal());
        cbEventoGlobal.setPrefWidth(280);
        cbEventoGlobal.setPromptText("Selecione um evento...");
        cbEventoGlobal.setConverter(new StringConverter<>() {
            @Override
            public String toString(EventoResumoDTO e) {
                return e == null ? "" : e.getTitulo() + " (" + e.getModalidade() + ")";
            }
            @Override
            public EventoResumoDTO fromString(String s) { return null; }
        });

        cbEventoGlobal.valueProperty().addListener((obs, o, n) -> {
            if (n != null && !n.equals(context.getEventoAtivo())) {
                context.setEventoAtivo(n);
            }
        });
        context.eventoAtivoProperty().addListener((obs, o, n) -> {
            if (n != null && !n.equals(cbEventoGlobal.getValue())) {
                cbEventoGlobal.setValue(n);
            }
        });

        lblApiStatus.getStyleClass().add("badge-online");
        seletorEventoBox.getChildren().addAll(lblEvAtivo, cbEventoGlobal, lblApiStatus);
        topbar.getChildren().addAll(titleBox, topSpacer, seletorEventoBox);

        boxBannerToast.setAlignment(Pos.CENTER_LEFT);
        boxBannerToast.setVisible(false);
        boxBannerToast.setManaged(false);
        lblBannerTexto.setWrapText(true);

        Region bannerSpacer = new Region();
        HBox.setHgrow(bannerSpacer, Priority.ALWAYS);

        Button btnFecharBanner = new Button("Dispensar");
        btnFecharBanner.setStyle("-fx-background-color: rgba(0,0,0,0.08); -fx-text-fill: inherit; -fx-font-weight: bold; -fx-padding: 3 10 3 10; -fx-background-radius: 6; -fx-cursor: hand;");
        btnFecharBanner.setOnAction(e -> ocultarBanner());

        boxBannerToast.getChildren().addAll(lblBannerTexto, bannerSpacer, btnFecharBanner);
        timerAutoDismiss.setOnFinished(e -> ocultarBanner());

        context.setNotificadorBanner(this::mostrarBanner);

        topContainer.getChildren().addAll(topbar, boxBannerToast);

        BorderPane mainArea = new BorderPane();
        mainArea.setTop(topContainer);
        mainArea.setCenter(contentArea);

        root.setLeft(sidebar);
        root.setCenter(mainArea);

        navEventos.fire();
        verificarStatusApi();

        return root;
    }

    private Button criarBotaoMenu(String texto, String svgPath) {
        Button btn = new Button(texto);
        btn.setGraphic(UiComponents.criarIconeSvg(svgPath, "#cbd5e1", 0.8));
        btn.setGraphicTextGap(12);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-btn");
        return btn;
    }

    private void navegarPara(Button botaoAtivo, List<Button> todos, Node pagina, String titulo, String subtitulo) {
        for (Button b : todos) {
            b.getStyleClass().setAll("button", "nav-btn");
        }
        botaoAtivo.getStyleClass().setAll("button", "nav-btn-active");

        lblPageTitle.setText(titulo);
        lblPageSubtitle.setText(subtitulo);
        contentArea.getChildren().setAll(pagina);
    }

    private void mostrarBanner(String texto, boolean sucesso) {
        timerAutoDismiss.stop();
        lblBannerTexto.setText(texto);
        if (sucesso) {
            boxBannerToast.setStyle("-fx-background-color: #dcfce7; -fx-padding: 10 24 10 24; -fx-border-color: #86efac; -fx-border-width: 0 0 1 0;");
            lblBannerTexto.setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
        } else {
            boxBannerToast.setStyle("-fx-background-color: #fee2e2; -fx-padding: 10 24 10 24; -fx-border-color: #fca5a5; -fx-border-width: 0 0 1 0;");
            lblBannerTexto.setStyle("-fx-text-fill: #991b1b; -fx-font-weight: bold;");
        }
        boxBannerToast.setVisible(true);
        boxBannerToast.setManaged(true);
        timerAutoDismiss.playFromStart();
    }

    private void ocultarBanner() {
        timerAutoDismiss.stop();
        boxBannerToast.setVisible(false);
        boxBannerToast.setManaged(false);
    }

    private void verificarStatusApi() {
        try {
            context.getApi().get("/api/eventos");
            lblApiStatus.setText("API Online");
            lblApiStatus.getStyleClass().setAll("label", "badge-online");
        } catch (Exception e) {
            lblApiStatus.setText("API Offline");
            lblApiStatus.getStyleClass().setAll("label", "badge-offline");
        }
    }
}
