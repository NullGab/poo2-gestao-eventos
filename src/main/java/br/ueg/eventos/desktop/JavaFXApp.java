package br.ueg.eventos.desktop;

import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.desktop.pages.LoginView;
import br.ueg.eventos.desktop.pages.MainShellView;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.net.URL;

public class JavaFXApp extends Application {

  private Stage primaryStage;
  private Scene mainScene;
  private AppContext context;

  @Override
  public void start(Stage stage) {
    this.primaryStage = stage;
    String apiUrl = System.getenv().getOrDefault("API_URL", "http://localhost:8080");
    this.context = new AppContext(apiUrl);

    Rectangle2D tela = Screen.getPrimary().getVisualBounds();
    double larguraInicial = Math.min(1240, tela.getWidth() * 0.95);
    double alturaInicial = Math.min(760, tela.getHeight() * 0.92);

    stage.setTitle("SisEventos UEG — Plataforma Desktop de Gerenciamento");
    stage.setMinWidth(Math.min(900, tela.getWidth()));
    stage.setMinHeight(Math.min(540, tela.getHeight()));

    Parent telaInicial = criarTelaLogin();
    mainScene = new Scene(telaInicial, larguraInicial, alturaInicial);

    URL cssUrl = getClass().getResource("/desktop.css");
    if (cssUrl != null) {
      mainScene.getStylesheets().add(cssUrl.toExternalForm());
    }

    stage.setX(tela.getMinX() + (tela.getWidth() - larguraInicial) / 2);
    stage.setY(tela.getMinY() + (tela.getHeight() - alturaInicial) / 2);
    stage.setScene(mainScene);
    stage.setMaximized(true);
    stage.show();
  }

  private Parent criarTelaLogin() {
    LoginView loginView = new LoginView(context, this::irParaDashboardPrincipal);
    return loginView.build();
  }

  private void irParaDashboardPrincipal() {
    UsuarioResponseDTO usuario = context.getOrganizadorLogado();
    if (usuario == null || usuario.getFuncao() == null) {
      return;
    }
    String funcao = String.valueOf(usuario.getFuncao()).trim().toUpperCase();
    if (!funcao.equals("ADMINISTRADOR") && !funcao.equals("ORGANIZADOR")) {
      context.setOrganizadorLogado(null);
      return;
    }
    MainShellView shell = new MainShellView(context, this::fazerLogout);
    mainScene.setRoot(shell.build());
  }

  private void fazerLogout() {
    context.setOrganizadorLogado(null);
    context.setEventoAtivo(null);
    mainScene.setRoot(criarTelaLogin());
  }
}
