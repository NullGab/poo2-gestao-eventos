package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.DesignarPapelDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import com.fasterxml.jackson.core.type.TypeReference;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AprovacaoUsuariosPage {

    private final AppContext context;
    private final ObservableList<UsuarioResponseDTO> listaUsuarios = FXCollections.observableArrayList();
    private final ComboBox<FuncaoUsuario> cbPapelPermitido = new ComboBox<>();
    private final Label lblRegraHierarquia = new Label();

    public AprovacaoUsuariosPage(AppContext context) {
        this.context = context;
    }

    private static int nivel(FuncaoUsuario f) {
        if (f == null) return 0;
        return switch (f) {
            case ADMINISTRADOR -> 4;
            case ORGANIZADOR -> 3;
            case PARTICIPANTE -> 2;
            case OUVINTE -> 1;
        };
    }

    public Node build() {
        VBox page = new VBox(20);
        page.setPadding(new Insets(24, 28, 24, 28));

        HBox mainRow = new HBox(20);
        VBox.setVgrow(mainRow, Priority.ALWAYS);

        // --- Tabela de Usuários Cadastrados ---
        VBox cardTabela = UiComponents.criarCard(
                "Contas Cadastradas & Solicitações de Acesso",
                "Selecione um usuário na tabela para aprovar seu cadastro e designar seu papel no sistema."
        );
        HBox.setHgrow(cardTabela, Priority.ALWAYS);

        TableView<UsuarioResponseDTO> tabela = new TableView<>(listaUsuarios);
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<UsuarioResponseDTO, String> colNome = new TableColumn<>("Nome Completo");
        colNome.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNome()));

        TableColumn<UsuarioResponseDTO, String> colEmail = new TableColumn<>("E-mail");
        colEmail.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<UsuarioResponseDTO, String> colPapel = new TableColumn<>("Papel Atual");
        colPapel.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFuncao()));
        colPapel.setMaxWidth(160);

        TableColumn<UsuarioResponseDTO, String> colId = new TableColumn<>("ID do Usuário");
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        tabela.getColumns().addAll(colNome, colEmail, colPapel, colId);

        Button btnRecarregar = UiComponents.botaoSecundario("↻ Atualizar Lista de Usuários");
        btnRecarregar.setOnAction(e -> carregarUsuarios());

        cardTabela.getChildren().addAll(tabela, btnRecarregar);

        // --- Painel Direito: Aprovação e Designação de Papel ---
        VBox cardDesignar = UiComponents.criarCard(
                "Aprovar & Designar Papel",
                "Você só pode atribuir papéis de nível igual ou inferior ao seu próprio papel."
        );
        cardDesignar.setPrefWidth(380);

        lblRegraHierarquia.setWrapText(true);
        lblRegraHierarquia.setStyle("-fx-background-color: #eff6ff; -fx-border-color: #bfdbfe; -fx-text-fill: #1e3a8a; -fx-padding: 10; -fx-background-radius: 8; -fx-border-radius: 8; -fx-font-weight: bold;");

        TextField txtUsuarioSelNome = new TextField();
        txtUsuarioSelNome.setEditable(false);
        txtUsuarioSelNome.setPromptText("Selecione na tabela ao lado...");

        TextField txtUsuarioSelId = new TextField();
        txtUsuarioSelId.setEditable(false);

        cbPapelPermitido.setMaxWidth(Double.MAX_VALUE);

        Button btnAprovarPapel = UiComponents.botaoSucesso("✓ Aprovar e Salvar Papel do Usuário");
        btnAprovarPapel.setMaxWidth(Double.MAX_VALUE);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                txtUsuarioSelNome.setText(newV.getNome() + " (" + newV.getEmail() + ")");
                txtUsuarioSelId.setText(newV.getId());
                try {
                    FuncaoUsuario fAtual = FuncaoUsuario.valueOf(newV.getFuncao());
                    if (cbPapelPermitido.getItems().contains(fAtual)) {
                        cbPapelPermitido.setValue(fAtual);
                    }
                } catch (Exception ignored) {}
            }
        });

        btnAprovarPapel.setOnAction(e -> {
            String idAlvo = txtUsuarioSelId.getText().trim();
            if (idAlvo.isEmpty()) {
                context.notificarErro("Selecione um usuário na tabela primeiro.");
                return;
            }
            if (context.getOrganizadorLogado() == null) {
                context.notificarErro("Faça login antes de aprovar usuários.");
                return;
            }
            FuncaoUsuario papelEscolhido = cbPapelPermitido.getValue();
            if (papelEscolhido == null) {
                context.notificarErro("Selecione o papel a ser designado.");
                return;
            }
            try {
                DesignarPapelDTO dto = new DesignarPapelDTO(
                        context.getOrganizadorLogado().getId(),
                        papelEscolhido.name()
                );
                context.getApi().put("/api/usuarios/" + idAlvo + "/papel", dto);
                context.notificarSucesso("Papel " + papelEscolhido.name() + " atribuído com sucesso ao usuário!");
                carregarUsuarios();
            } catch (Exception ex) {
                context.notificarErro(ex.getMessage());
            }
        });

        cardDesignar.getChildren().addAll(
                lblRegraHierarquia,
                UiComponents.campoComRotulo("Usuário Selecionado", txtUsuarioSelNome),
                UiComponents.campoComRotulo("ID do Usuário", txtUsuarioSelId),
                UiComponents.campoComRotulo("Novo Papel Designado (Limitado ao seu nível)", cbPapelPermitido),
                new Separator(),
                btnAprovarPapel
        );

        context.organizadorLogadoProperty().addListener((obs, o, n) -> atualizarOpcoesDePapel());
        atualizarOpcoesDePapel();
        carregarUsuarios();

        mainRow.getChildren().addAll(cardTabela, cardDesignar);
        page.getChildren().add(mainRow);
        return page;
    }

    public void atualizarOpcoesDePapel() {
        UsuarioResponseDTO logado = context.getOrganizadorLogado();
        FuncaoUsuario meuPapel = FuncaoUsuario.PARTICIPANTE;
        if (logado != null && logado.getFuncao() != null) {
            try {
                meuPapel = FuncaoUsuario.valueOf(logado.getFuncao());
            } catch (Exception ignored) {}
        }

        int meuNivel = nivel(meuPapel);
        List<FuncaoUsuario> permitidos = Arrays.stream(FuncaoUsuario.values())
                .filter(f -> nivel(f) <= meuNivel)
                .collect(Collectors.toList());

        cbPapelPermitido.setItems(FXCollections.observableArrayList(permitidos));
        if (!permitidos.isEmpty()) {
            cbPapelPermitido.getSelectionModel().selectFirst();
        }

        lblRegraHierarquia.setText("Seu Papel Atual: " + meuPapel.name()
                + "\nPapéis que você pode designar: "
                + permitidos.stream().map(Enum::name).collect(Collectors.joining(", ")));
    }
    public void carregarUsuarios() {
      try {
        String json = context.getApi().get("/api/usuarios");
        List<UsuarioResponseDTO> lista = context.getApi().fromJsonList(json, UsuarioResponseDTO.class);
        listaUsuarios.setAll(lista);
      } catch (Exception ex) {
        context.notificarErro("Erro ao carregar usuários: " + ex.getMessage());
      }
    }}
