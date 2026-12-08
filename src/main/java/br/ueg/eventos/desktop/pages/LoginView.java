package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.LoginDTO;
import br.ueg.eventos.application.dto.RegistrarUsuarioDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LoginView {

  private final AppContext context;
  private final Runnable onLoginSuccess;

  public LoginView(AppContext context, Runnable onLoginSuccess) {
    this.context = context;
    this.onLoginSuccess = onLoginSuccess;
  }

  public Parent build() {
    HBox root = new HBox();

    VBox leftPanel = new VBox(20);
    leftPanel.getStyleClass().add("login-left-panel");
    leftPanel.setPrefWidth(460);
    leftPanel.setAlignment(Pos.CENTER_LEFT);

    Label badge = new Label("UNIVERSIDADE ESTADUAL DE GOIÁS");
    badge.setStyle("-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: #38bdf8; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 6 12 6 12; -fx-background-radius: 20;");

    Label title = new Label("SisEventos UEG\nBackoffice Desktop");
    title.getStyleClass().add("login-brand-title");

    Label desc = new Label(
        "Plataforma dedicada à Comissão Organizadora e Coordenação Acadêmica.\n\n" +
        "• Planejamento e publicação de Simpósios, Congressos e Workshops\n" +
        "• Gestão de auditórios, laboratórios e capacidade de locais\n" +
        "• Alocação de palestrantes, ministrantes e cargas horárias\n" +
        "• Moderação de inscrições realizadas pelo portal Web\n" +
        "• Auditoria de presença via QR Code e relatórios consolidados"
    );
    desc.getStyleClass().add("login-brand-subtitle");
    desc.setWrapText(true);

    Region spacer = new Region();
    VBox.setVgrow(spacer, Priority.ALWAYS);

    Label footer = new Label("Conectado ao servidor: " + context.getApiUrl());
    footer.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

    leftPanel.getChildren().addAll(badge, title, desc, spacer, footer);

    StackPane rightPanel = new StackPane();
    HBox.setHgrow(rightPanel, Priority.ALWAYS);
    rightPanel.setPadding(new Insets(40));

    VBox card = new VBox(18);
    card.getStyleClass().add("login-card");
    card.setMaxWidth(430);
    card.setMaxHeight(Region.USE_PREF_SIZE);

    Label lblHeader = new Label("Acesso da Organização");
    lblHeader.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

    Label lblSub = new Label("Autentique-se com sua conta de organizador ou cadastre um novo membro da equipe.");
    lblSub.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12.5px;");
    lblSub.setWrapText(true);

    Label lblFeedback = new Label();
    lblFeedback.setWrapText(true);
    lblFeedback.setVisible(false);
    lblFeedback.setManaged(false);

    HBox toggleBar = new HBox(8);
    Button btnModoLogin = UiComponents.botaoPrimario("Já tenho conta");
    Button btnModoCadastro = UiComponents.botaoSecundario("Criar conta de Organizador");
    btnModoLogin.setMaxWidth(Double.MAX_VALUE);
    btnModoCadastro.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(btnModoLogin, Priority.ALWAYS);
    HBox.setHgrow(btnModoCadastro, Priority.ALWAYS);
    toggleBar.getChildren().addAll(btnModoLogin, btnModoCadastro);

    StackPane formHolder = new StackPane();

    VBox formLogin = new VBox(14);
    TextField txtEmailLogin = new TextField();
    txtEmailLogin.setPromptText("organizador@ueg.br");
    PasswordField txtSenhaLogin = new PasswordField();
    txtSenhaLogin.setPromptText("••••••••");
    Button btnEntrar = UiComponents.botaoPrimario("Entrar no Painel de Gerenciamento →");
    btnEntrar.setMaxWidth(Double.MAX_VALUE);

    formLogin.getChildren().addAll(
        UiComponents.campoComRotulo("E-mail Institucional", txtEmailLogin),
        UiComponents.campoComRotulo("Senha de Acesso", txtSenhaLogin),
        btnEntrar
    );

    VBox formCadastro = new VBox(14);
    formCadastro.setVisible(false);
    formCadastro.setManaged(false);

    TextField txtNomeCad = new TextField();
    txtNomeCad.setPromptText("Prof. Dr. Nome Completo");
    TextField txtEmailCad = new TextField();
    txtEmailCad.setPromptText("coordenacao@ueg.br");
    PasswordField txtSenhaCad = new PasswordField();
    txtSenhaCad.setPromptText("Mínimo 6 caracteres");
    Button btnRegistrar = UiComponents.botaoSucesso("Registrar e Acessar Painel →");
    btnRegistrar.setMaxWidth(Double.MAX_VALUE);

    formCadastro.getChildren().addAll(
        UiComponents.campoComRotulo("Nome do Organizador / Coordenador", txtNomeCad),
        UiComponents.campoComRotulo("E-mail", txtEmailCad),
        UiComponents.campoComRotulo("Definir Senha", txtSenhaCad),
        btnRegistrar
    );

    formHolder.getChildren().addAll(formLogin, formCadastro);

    btnModoLogin.setOnAction(e -> {
      formLogin.setVisible(true);
      formLogin.setManaged(true);
      formCadastro.setVisible(false);
      formCadastro.setManaged(false);
      btnModoLogin.getStyleClass().setAll("button", "btn-primary");
      btnModoCadastro.getStyleClass().setAll("button", "btn-secondary");
      lblFeedback.setVisible(false);
      lblFeedback.setManaged(false);
    });

    btnModoCadastro.setOnAction(e -> {
      formLogin.setVisible(false);
      formLogin.setManaged(false);
      formCadastro.setVisible(true);
      formCadastro.setManaged(true);
      btnModoCadastro.getStyleClass().setAll("button", "btn-primary");
      btnModoLogin.getStyleClass().setAll("button", "btn-secondary");
      lblFeedback.setVisible(false);
      lblFeedback.setManaged(false);
    });

    btnEntrar.setOnAction(e -> {
      try {
        LoginDTO dto = new LoginDTO(txtEmailLogin.getText().trim(), txtSenhaLogin.getText());
        String resp = context.getApi().post("/api/usuarios/login", dto);
        UsuarioResponseDTO user = context.getApi().fromJson(resp, UsuarioResponseDTO.class);

        if (!podeAcessarDesktop(user)) {
          exibirErroInline(
              lblFeedback,
              "Acesso restrito: contas com perfil " + user.getFuncao()
                  + " não podem acessar o aplicativo desktop. Solicite aprovação à organização."
          );
          return;
        }

        context.setOrganizadorLogado(user);
        onLoginSuccess.run();
      } catch (Exception ex) {
        exibirErroInline(lblFeedback, ex.getMessage());
      }
    });

    btnRegistrar.setOnAction(e -> {
      try {
        RegistrarUsuarioDTO dto = new RegistrarUsuarioDTO(
            txtNomeCad.getText().trim(),
            txtEmailCad.getText().trim(),
            txtSenhaCad.getText()
        );
        String resp = context.getApi().post("/api/usuarios/registrar", dto);
        UsuarioResponseDTO user = context.getApi().fromJson(resp, UsuarioResponseDTO.class);

        if (!podeAcessarDesktop(user)) {
          txtNomeCad.clear();
          txtEmailCad.clear();
          txtSenhaCad.clear();
          exibirAvisoInline(
              lblFeedback,
              "Conta criada com perfil " + user.getFuncao()
                  + ". Aguarde um Administrador ou Organizador aprovar seu acesso antes de entrar."
          );
          return;
        }

        context.setOrganizadorLogado(user);
        onLoginSuccess.run();
      } catch (Exception ex) {
        exibirErroInline(lblFeedback, ex.getMessage());
      }
    });

    card.getChildren().addAll(lblHeader, lblSub, toggleBar, new Separator(), lblFeedback, formHolder);
    rightPanel.getChildren().add(card);

    root.getChildren().addAll(leftPanel, rightPanel);
    return root;
  }

  private boolean podeAcessarDesktop(UsuarioResponseDTO usuario) {
    if (usuario == null || usuario.getFuncao() == null) {
      return false;
    }
    String funcao = String.valueOf(usuario.getFuncao()).trim().toUpperCase();
    return funcao.equals("ADMINISTRADOR") || funcao.equals("ORGANIZADOR");
  }

  private void exibirErroInline(Label lbl, String msg) {
    lbl.setText("⚠ " + msg);
    lbl.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fecaca; -fx-text-fill: #b91c1c; -fx-padding: 10; -fx-background-radius: 7; -fx-border-radius: 7;");
    lbl.setVisible(true);
    lbl.setManaged(true);
  }

  private void exibirAvisoInline(Label lbl, String msg) {
    lbl.setText("ℹ " + msg);
    lbl.setStyle("-fx-background-color: #fffbeb; -fx-border-color: #fde68a; -fx-text-fill: #92400e; -fx-padding: 10; -fx-background-radius: 7; -fx-border-radius: 7;");
    lbl.setVisible(true);
    lbl.setManaged(true);
  }
}
