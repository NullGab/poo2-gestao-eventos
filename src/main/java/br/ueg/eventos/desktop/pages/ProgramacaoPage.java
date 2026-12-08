package br.ueg.eventos.desktop.pages;

import br.ueg.eventos.application.dto.AtividadeResumoDTO;
import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.LocalDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.application.dto.VincularPessoaAtividadeDTO;
import br.ueg.eventos.desktop.AppContext;
import br.ueg.eventos.desktop.UiComponents;
import br.ueg.eventos.domain.model.PapelNaAtividade;
import br.ueg.eventos.domain.model.TipoAtividade;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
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
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ProgramacaoPage {

  private final AppContext context;
  private final ObservableList<LocalDTO> locaisDoEvento = FXCollections.observableArrayList();
  private final ObservableList<String> vinculosRecentes = FXCollections.observableArrayList();
  private static final DateTimeFormatter FMT_BANNER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  public ProgramacaoPage(AppContext context) {
    this.context = context;
  }

  public Node build() {
    VBox page = new VBox(18);
    page.setPadding(new Insets(20, 26, 36, 26));
    page.setMinHeight(Region.USE_PREF_SIZE);

    HBox bannerContexto = new HBox(12);
    bannerContexto.setAlignment(Pos.CENTER_LEFT);
    bannerContexto.setStyle("-fx-background-color: #eff6ff; -fx-border-color: #bfdbfe; -fx-border-radius: 10; -fx-background-radius: 10; -fx-padding: 10 16 10 16;");
    Node iconBanner = UiComponents.criarIconeSvg(UiComponents.SVG_LOCATION, "#1e3a8a", 0.85);
    Label lblInfoEvento = new Label();
    lblInfoEvento.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e3a8a; -fx-font-size: 13px;");
    atualizarTextoBanner(lblInfoEvento, context.getEventoAtivo());

    UiComponents.SeletorDataHora seletorInicio = new UiComponents.SeletorDataHora(LocalDate.now().plusDays(7), 9, 0);
    UiComponents.SeletorDataHora seletorFim = new UiComponents.SeletorDataHora(LocalDate.now().plusDays(7), 11, 0);

    context.eventoAtivoProperty().addListener((obs, o, n) -> {
      atualizarTextoBanner(lblInfoEvento, n);
      carregarLocaisDoEventoAtivo();
      context.recarregarAtividadesDoEventoAtivo();
      vinculosRecentes.clear();
    });
    bannerContexto.getChildren().addAll(iconBanner, lblInfoEvento);

    HBox grid = new HBox(18);

    VBox colLocais = new VBox(16);
    colLocais.setPrefWidth(340);

    VBox cardNovoLocal = UiComponents.criarCard(
        "1. Locais do Evento",
        "Cadastre ou exclua salas, laboratórios e auditórios vinculados ao Evento Ativo."
    );

    TextField txtNomeLocal = new TextField();
    txtNomeLocal.setPromptText("Ex: Auditório Principal / Lab 02");

    TextField txtCapLocal = new TextField("50");
    txtCapLocal.setPromptText("Capacidade inteira > 0");

    Button btnCadastrarLocal = UiComponents.botaoPrimario("+ Vincular Local ao Evento");
    btnCadastrarLocal.setMaxWidth(Double.MAX_VALUE);

    ListView<LocalDTO> listaLocaisView = new ListView<>(locaisDoEvento);
    listaLocaisView.setPrefHeight(220);
    VBox.setVgrow(listaLocaisView, Priority.ALWAYS);
    listaLocaisView.setPlaceholder(new Label("Nenhum local cadastrado neste evento."));

    listaLocaisView.setCellFactory(lv -> new ListCell<>() {
      private final Label lblNome = new Label();
      private final Region spacer = new Region();
      private final Button btnExcluir = UiComponents.botaoPerigo("Excluir");
      private final HBox box = new HBox(8, lblNome, spacer, btnExcluir);

      {
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(spacer, Priority.ALWAYS);
        btnExcluir.setStyle("-fx-padding: 3 8 3 8; -fx-font-size: 11px;");
        btnExcluir.setOnAction(e -> {
          LocalDTO item = getItem();
          if (item != null) {
            excluirLocalVinculado(item);
          }
        });
      }

      @Override
      protected void updateItem(LocalDTO item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
          setGraphic(null);
        } else {
          lblNome.setText(item.toString());
          lblNome.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
          setGraphic(box);
        }
      }
    });

    cardNovoLocal.getChildren().addAll(
        UiComponents.campoComRotulo("Nome do Local / Sala", txtNomeLocal),
        UiComponents.campoComRotulo("Capacidade Máxima", txtCapLocal),
        btnCadastrarLocal,
        new Separator(),
        new Label("Locais vinculados (clique em Excluir p/ remover):"),
        listaLocaisView
    );
    VBox.setVgrow(cardNovoLocal, Priority.ALWAYS);
    colLocais.getChildren().add(cardNovoLocal);

    VBox cardAtividade = UiComponents.criarCard(
        "2. Cadastrar Atividade",
        "Escolha o local vinculado e defina a data e horário no calendário."
    );
    HBox.setHgrow(cardAtividade, Priority.ALWAYS);

    ComboBox<LocalDTO> cbLocalEvento = new ComboBox<>(locaisDoEvento);
    cbLocalEvento.setPromptText("Selecione um local cadastrado no Passo 1...");
    cbLocalEvento.setMaxWidth(Double.MAX_VALUE);

    TextField txtTituloAtiv = new TextField();
    txtTituloAtiv.setPromptText("Ex: Palestra de Abertura / Minicurso Java");

    TextArea txtDescAtiv = new TextArea();
    txtDescAtiv.setPromptText("Descrição e ementa da atividade...");
    txtDescAtiv.setPrefRowCount(3);

    ComboBox<TipoAtividade> cbTipoAtiv = new ComboBox<>(FXCollections.observableArrayList(TipoAtividade.values()));
    cbTipoAtiv.getSelectionModel().selectFirst();

    Button btnSalvarAtividade = UiComponents.botaoSucesso("Cadastrar Atividade no Evento");
    btnSalvarAtividade.setMaxWidth(Double.MAX_VALUE);

    cardAtividade.getChildren().addAll(
        UiComponents.campoComRotulo("Local do Evento (Cadastrado no Passo 1)", cbLocalEvento),
        UiComponents.campoComRotulo("Título da Atividade", txtTituloAtiv),
        UiComponents.campoComRotulo("Descrição / Ementa", txtDescAtiv),
        UiComponents.campoComRotulo("Tipo de Atividade", cbTipoAtiv),
        UiComponents.campoComRotulo("Data e Hora de Início da Atividade", seletorInicio),
        UiComponents.campoComRotulo("Data e Hora de Término da Atividade", seletorFim),
        new Separator(),
        btnSalvarAtividade
    );

    VBox colVinculo = new VBox(16);
    colVinculo.setPrefWidth(370);

    VBox cardVinculo = UiComponents.criarCard(
        "3. Vincular Palestrante / Equipe",
        "Pesquise e selecione a atividade e o usuário pelo nome."
    );

    ComboBox<AtividadeResumoDTO> cbAtividadeAlvo = new ComboBox<>();
    cbAtividadeAlvo.setPromptText("Selecione a atividade...");
    VBox seletorAtividadeBox = UiComponents.criarSeletorComBusca(
        "Buscar atividade por título ou local...",
        context.getListaAtividadesDoEvento(),
        cbAtividadeAlvo,
        a -> a.getTitulo() + " [" + a.getTipo() + " - " + a.getLocal() + "]"
    );

    ComboBox<UsuarioResponseDTO> cbUsuarioAlvo = new ComboBox<>();
    cbUsuarioAlvo.setPromptText("Selecione o usuário/palestrante...");
    VBox seletorUsuarioBox = UiComponents.criarSeletorComBusca(
        "Buscar pessoa por nome ou e-mail...",
        context.getListaUsuariosGlobal(),
        cbUsuarioAlvo,
        u -> u.getNome() + " (" + u.getEmail() + ")"
    );

    ComboBox<PapelNaAtividade> cbPapel = new ComboBox<>(FXCollections.observableArrayList(PapelNaAtividade.values()));
    cbPapel.getSelectionModel().selectFirst();

    TextField txtCargaHoraria = new TextField("4");

    Button btnVincular = UiComponents.botaoPrimario("Vincular Pessoa Selecionada à Atividade");
    btnVincular.setMaxWidth(Double.MAX_VALUE);

    ListView<String> listaVinculosView = new ListView<>(vinculosRecentes);
    listaVinculosView.setPrefHeight(110);
    listaVinculosView.setPlaceholder(new Label("Nenhum vínculo registrado nesta sessão."));

    cardVinculo.getChildren().addAll(
        UiComponents.campoComRotulo("Selecionar Atividade do Evento", seletorAtividadeBox),
        UiComponents.campoComRotulo("Selecionar Usuário / Palestrante", seletorUsuarioBox),
        UiComponents.campoComRotulo("Papel na Atividade", cbPapel),
        UiComponents.campoComRotulo("Carga Horária (h)", txtCargaHoraria),
        new Separator(),
        btnVincular,
        new Label("Vínculos registrados:"),
        listaVinculosView
    );
    VBox.setVgrow(cardVinculo, Priority.ALWAYS);
    colVinculo.getChildren().add(cardVinculo);

    VBox cardTabelaAtividades = UiComponents.criarCard(
        "Atividades Cadastradas no Evento",
        "Clique em uma atividade para selecioná-la automaticamente no painel de vínculos acima."
    );

    TableView<AtividadeResumoDTO> tabelaAtividades = new TableView<>(context.getListaAtividadesDoEvento());
    tabelaAtividades.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    tabelaAtividades.setMinHeight(220);
    tabelaAtividades.setPrefHeight(260);
    tabelaAtividades.setPlaceholder(new Label("Nenhuma atividade cadastrada para este evento."));

    TableColumn<AtividadeResumoDTO, String> colTitulo = new TableColumn<>("Título");
    colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));

    TableColumn<AtividadeResumoDTO, String> colTipo = new TableColumn<>("Tipo");
    colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
    colTipo.setMaxWidth(140);

    TableColumn<AtividadeResumoDTO, String> colLocal = new TableColumn<>("Local");
    colLocal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocal()));
    colLocal.setMaxWidth(180);

    TableColumn<AtividadeResumoDTO, String> colInicio = new TableColumn<>("Início");
    colInicio.setCellValueFactory(d -> new SimpleStringProperty(
        d.getValue().getDataHoraInicio() != null ? d.getValue().getDataHoraInicio().format(FMT_BANNER) : ""
    ));
    colInicio.setMaxWidth(150);

    TableColumn<AtividadeResumoDTO, String> colFim = new TableColumn<>("Término");
    colFim.setCellValueFactory(d -> new SimpleStringProperty(
        d.getValue().getDataHoraFim() != null ? d.getValue().getDataHoraFim().format(FMT_BANNER) : ""
    ));
    colFim.setMaxWidth(150);

    TableColumn<AtividadeResumoDTO, String> colDesc = new TableColumn<>("Descrição");
    colDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescricao()));

    tabelaAtividades.getColumns().add(colTitulo);
    tabelaAtividades.getColumns().add(colTipo);
    tabelaAtividades.getColumns().add(colLocal);
    tabelaAtividades.getColumns().add(colInicio);
    tabelaAtividades.getColumns().add(colFim);
    tabelaAtividades.getColumns().add(colDesc);

    tabelaAtividades.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
      if (newV != null) {
        cbAtividadeAlvo.setValue(newV);
      }
    });

    Button btnAtualizarAtividades = UiComponents.botaoSecundario("Atualizar Lista de Atividades");
    btnAtualizarAtividades.setOnAction(e -> context.recarregarAtividadesDoEventoAtivo());

    cardTabelaAtividades.getChildren().addAll(tabelaAtividades, btnAtualizarAtividades);

    btnCadastrarLocal.setOnAction(e -> {
      EventoResumoDTO ev = context.getEventoAtivo();
      if (ev == null) {
        context.notificarErro("Selecione um Evento Ativo no topo da janela antes de cadastrar locais.");
        return;
      }
      try {
        Integer cap = txtCapLocal.getText().isBlank() ? null : Integer.parseInt(txtCapLocal.getText().trim());
        LocalDTO dto = new LocalDTO(UUID.randomUUID().toString(), txtNomeLocal.getText().trim(), cap);
        String resp = context.getApi().post("/api/eventos/" + ev.getId() + "/locais", dto);
        LocalDTO salvo = context.getApi().fromJson(resp, LocalDTO.class);

        locaisDoEvento.add(salvo);
        cbLocalEvento.getSelectionModel().select(salvo);
        txtNomeLocal.clear();
        context.notificarSucesso("Local \"" + salvo.getNome() + "\" vinculado ao evento!");
      } catch (Exception ex) {
        context.notificarErro(ex.getMessage());
      }
    });

    btnSalvarAtividade.setOnAction(e -> {
      EventoResumoDTO ev = context.getEventoAtivo();
      if (ev == null) {
        context.notificarErro("Selecione um Evento Ativo primeiro.");
        return;
      }
      LocalDTO localSel = cbLocalEvento.getValue();
      if (localSel == null) {
        context.notificarErro("Cadastre e selecione um Local do Evento (Passo 1) antes de criar a atividade.");
        return;
      }
      try {
        Map<String, Object> payload = new HashMap<>();
        payload.put("titulo", txtTituloAtiv.getText().trim());
        payload.put("descricao", txtDescAtiv.getText().trim());
        payload.put("tipo", cbTipoAtiv.getValue().name());
        payload.put("dataInicio", seletorInicio.getZonedDateTime());
        payload.put("dataFim", seletorFim.getZonedDateTime());
        payload.put("localId", localSel.getId());
        payload.put("localNome", localSel.getNome());
        payload.put("localCapacidade", localSel.getCapacidade());

        context.getApi().post("/api/eventos/" + ev.getId() + "/atividades", payload);
        context.recarregarAtividadesDoEventoAtivo();
        if (!context.getListaAtividadesDoEvento().isEmpty()) {
          cbAtividadeAlvo.getSelectionModel().selectLast();
        }

        txtTituloAtiv.clear();
        txtDescAtiv.clear();
        context.notificarSucesso("Atividade cadastrada no local \"" + localSel.getNome() + "\"!");
      } catch (Exception ex) {
        context.notificarErro(ex.getMessage());
      }
    });

    btnVincular.setOnAction(e -> {
      EventoResumoDTO ev = context.getEventoAtivo();
      if (ev == null) {
        context.notificarErro("Selecione um Evento Ativo primeiro.");
        return;
      }
      AtividadeResumoDTO ativSel = cbAtividadeAlvo.getValue();
      UsuarioResponseDTO userSel = cbUsuarioAlvo.getValue();
      if (ativSel == null) {
        context.notificarErro("Selecione uma Atividade na lista para vincular.");
        return;
      }
      if (userSel == null) {
        context.notificarErro("Selecione um Usuário na lista para vincular.");
        return;
      }
      try {
        int carga = Integer.parseInt(txtCargaHoraria.getText().trim());
        VincularPessoaAtividadeDTO dto = new VincularPessoaAtividadeDTO();
        dto.setIdUsuario(userSel.getId());
        dto.setPapelNaAtividade(cbPapel.getValue());
        dto.setCargaHoraria(carga);

        context.getApi().post("/api/eventos/" + ev.getId() + "/atividades/" + ativSel.getId() + "/vinculos", dto);
        vinculosRecentes.add(0, userSel.getNome() + " • " + cbPapel.getValue() + " (" + carga + "h) → " + ativSel.getTitulo());
        context.notificarSucesso(userSel.getNome() + " vinculado(a) como " + cbPapel.getValue() + " em \"" + ativSel.getTitulo() + "\"!");
      } catch (Exception ex) {
        context.notificarErro(ex.getMessage());
      }
    });

    grid.getChildren().addAll(colLocais, cardAtividade, colVinculo);
    page.getChildren().addAll(bannerContexto, grid, cardTabelaAtividades);

    carregarLocaisDoEventoAtivo();
    context.recarregarAtividadesDoEventoAtivo();
    context.recarregarUsuariosGlobal();
    return page;
  }

  private void excluirLocalVinculado(LocalDTO local) {
    EventoResumoDTO ev = context.getEventoAtivo();
    if (ev == null) {
      return;
    }
    try {
      context.getApi().delete("/api/eventos/" + ev.getId() + "/locais/" + local.getId());
      locaisDoEvento.remove(local);
      context.notificarSucesso("Local \"" + local.getNome() + "\" removido do evento.");
    } catch (Exception ex) {
      context.notificarErro(ex.getMessage());
    }
  }

  public void carregarLocaisDoEventoAtivo() {
    EventoResumoDTO ev = context.getEventoAtivo();
    if (ev == null) {
      locaisDoEvento.clear();
      return;
    }
    try {
      String json = context.getApi().get("/api/eventos/" + ev.getId() + "/locais");
      List<LocalDTO> lista = context.getApi().fromJsonList(json, LocalDTO.class);
      locaisDoEvento.setAll(lista);
    } catch (Exception ignored) {
      locaisDoEvento.clear();
    }
  }

  private void atualizarTextoBanner(Label lbl, EventoResumoDTO ev) {
    if (ev == null) {
      lbl.setText("Nenhum Evento Ativo selecionado. Escolha um evento no seletor do topo.");
    } else {
      String ini = ev.getDataInicio() != null ? ev.getDataInicio().format(FMT_BANNER) : "";
      String fim = ev.getDataFim() != null ? ev.getDataFim().format(FMT_BANNER) : "";
      lbl.setText(String.format("Evento Ativo: %s  |  Período válido p/ atividades: %s até %s",
          ev.getTitulo(), ini, fim));
    }
  }
}
