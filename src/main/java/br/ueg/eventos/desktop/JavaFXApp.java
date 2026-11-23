package br.ueg.eventos.desktop;

import br.ueg.eventos.desktop.pages.LoginView;
import br.ueg.eventos.desktop.pages.MainShellView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

        stage.setTitle("SisEventos UEG — Plataforma Desktop de Gerenciamento");
        stage.setMinWidth(1120);
        stage.setMinHeight(720);

        Parent telaInicial = criarTelaLogin();
        mainScene = new Scene(telaInicial, 1240, 780);

        URL cssUrl = getClass().getResource("/desktop.css");
        if (cssUrl != null) {
            mainScene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setScene(mainScene);
        stage.show();
    }

    private Parent criarTelaLogin() {
        LoginView loginView = new LoginView(context, this::irParaDashboardPrincipal);
        return loginView.build();
    }

    private void irParaDashboardPrincipal() {
        MainShellView shell = new MainShellView(context, this::fazerLogout);
        mainScene.setRoot(shell.build());
    }

    private void fazerLogout() {
        context.setOrganizadorLogado(null);
        context.setEventoAtivo(null);
        mainScene.setRoot(criarTelaLogin());
    }
}
