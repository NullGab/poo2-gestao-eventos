package br.ueg.eventos.desktop;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class UiComponents {

    // Caminhos SVG vetoriais (compatíveis com qualquer distribuição Linux sem depender de fontes de Emoji)
    public static final String SVG_CALENDAR = "M19 4h-1V2h-2v2H8V2H6v2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 16H5V10h14v10zm0-12H5V6h14v2z";
    public static final String SVG_LOCATION = "M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z";
    public static final String SVG_USERS    = "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";
    public static final String SVG_QRCODE   = "M3 11h8V3H3v8zm2-6h4v4H5V5zM3 21h8v-8H3v8zm2-6h4v4H5v-4zm8-12v8h8V3h-8zm6 6h-4V5h4v4zm-6 4h2v2h-2v-2zm2 2h2v2h-2v-2zm-2 2h2v2h-2v-2zm4 0h2v2h-2v-2zm2 2h2v2h-2v-2zm0-4h2v2h-2v-2zm-4-2h2v2h-2v-2z";
    public static final String SVG_SHIELD   = "M12 1L3 5v6c0 5.55 3.84 10.74 9 12 5.16-1.26 9-6.45 9-12V5l-9-4zm-2 16l-4-4 1.41-1.41L10 14.17l6.59-6.59L18 9l-8 8z";
    public static final String SVG_LOGOUT   = "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z";
    public static final String SVG_TRASH    = "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z";

    public static Node criarIconeSvg(String svgPathData, String hexColor, double scale) {
        SVGPath path = new SVGPath();
        path.setContent(svgPathData);
        path.setFill(Color.web(hexColor));
        path.setScaleX(scale);
        path.setScaleY(scale);
        StackPane wrapper = new StackPane(path);
        wrapper.setPrefSize(20, 20);
        wrapper.setMinSize(20, 20);
        wrapper.setMaxSize(20, 20);
        return wrapper;
    }

    /**
     * Componente visual composto por DatePicker (Calendário) + ComboBox de Hora + ComboBox de Minuto.
     */
    public static class SeletorDataHora extends HBox {
        private final DatePicker datePicker = new DatePicker();
        private final ComboBox<String> cbHora = new ComboBox<>();
        private final ComboBox<String> cbMinuto = new ComboBox<>();

        public SeletorDataHora(LocalDate dataPadrao, int horaPadrao, int minutoPadrao) {
            super(6);
            setAlignment(Pos.CENTER_LEFT);

            datePicker.setValue(dataPadrao);
            datePicker.setEditable(false);
            datePicker.setPrefWidth(135);
            HBox.setHgrow(datePicker, Priority.ALWAYS);

            List<String> horas = new ArrayList<>();
            for (int h = 0; h < 24; h++) {
                horas.add(String.format("%02d", h));
            }
            cbHora.setItems(FXCollections.observableArrayList(horas));
            cbHora.setValue(String.format("%02d", horaPadrao));
            cbHora.setPrefWidth(72);

            cbMinuto.setItems(FXCollections.observableArrayList("00", "15", "30", "45"));
            cbMinuto.setValue(String.format("%02d", minutoPadrao));
            cbMinuto.setPrefWidth(72);

            Label lblDoisPontos = new Label(":");
            lblDoisPontos.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");

            getChildren().addAll(datePicker, cbHora, lblDoisPontos, cbMinuto);
        }

        public ZonedDateTime getZonedDateTime() {
            LocalDate d = datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now();
            int h = Integer.parseInt(cbHora.getValue() != null ? cbHora.getValue() : "08");
            int m = Integer.parseInt(cbMinuto.getValue() != null ? cbMinuto.getValue() : "00");
            return LocalDateTime.of(d, LocalTime.of(h, m)).atZone(ZoneId.systemDefault());
        }
    }

    /**
     * Cria um bloco com Campo de Busca Rápida acoplado a um ComboBox formatado,
     * permitindo localizar qualquer item pelo nome/título sem digitar UUIDs.
     */
    public static <T> VBox criarSeletorComBusca(
            String placeholderBusca,
            ObservableList<T> fonteOriginal,
            ComboBox<T> comboAlvo,
            Function<T, String> formatadorTexto) {

        FilteredList<T> filtrada = new FilteredList<>(fonteOriginal, p -> true);
        comboAlvo.setItems(filtrada);
        comboAlvo.setMaxWidth(Double.MAX_VALUE);

        comboAlvo.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T obj) {
                return obj == null ? "" : formatadorTexto.apply(obj);
            }
            @Override
            public T fromString(String s) {
                return null;
            }
        });

        javafx.scene.control.TextField txtFiltro = new javafx.scene.control.TextField();
        txtFiltro.setPromptText(placeholderBusca);
        txtFiltro.textProperty().addListener((obs, oldV, termo) -> {
            String t = termo == null ? "" : termo.toLowerCase().trim();
            filtrada.setPredicate(item -> {
                if (t.isEmpty()) return true;
                return formatadorTexto.apply(item).toLowerCase().contains(t);
            });
            if (!filtrada.isEmpty() && comboAlvo.getValue() == null) {
                comboAlvo.getSelectionModel().selectFirst();
            }
        });

        VBox box = new VBox(5, txtFiltro, comboAlvo);
        return box;
    }

    public static VBox criarCard(String titulo, String subtitulo) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        VBox header = new VBox(3);
        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("card-title");
        header.getChildren().add(lblTitulo);

        if (subtitulo != null && !subtitulo.isBlank()) {
            Label lblSub = new Label(subtitulo);
            lblSub.getStyleClass().add("card-subtitle");
            lblSub.setWrapText(true);
            header.getChildren().add(lblSub);
        }

        card.getChildren().addAll(header, new Separator());
        return card;
    }

    public static VBox criarKpiCard(String titulo, Label lblValor, String corDestaqueHex) {
        VBox box = new VBox(6);
        box.getStyleClass().add("kpi-card");
        box.setStyle("-fx-border-width: 0 0 0 4; -fx-border-color: " + corDestaqueHex + ";");
        HBox.setHgrow(box, Priority.ALWAYS);

        Label lblTit = new Label(titulo.toUpperCase());
        lblTit.getStyleClass().add("kpi-label");
        lblValor.getStyleClass().add("kpi-value");

        box.getChildren().addAll(lblTit, lblValor);
        return box;
    }

    public static VBox campoComRotulo(String rotulo, Node input) {
        VBox box = new VBox(5);
        Label lbl = new Label(rotulo);
        lbl.getStyleClass().add("field-label");
        if (input instanceof Region r) {
            r.setMaxWidth(Double.MAX_VALUE);
        }
        box.getChildren().addAll(lbl, input);
        return box;
    }

    public static Button botaoPrimario(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("btn-primary");
        return b;
    }

    public static Button botaoSucesso(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("btn-success");
        return b;
    }

    public static Button botaoPerigo(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("btn-danger");
        return b;
    }

    public static Button botaoSecundario(String texto) {
        Button b = new Button(texto);
        b.getStyleClass().add("btn-secondary");
        return b;
    }

    public static void mostrarDialogoErro(String titulo, String detalhe) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro na Operação");
        alert.setHeaderText(titulo);
        alert.setContentText(detalhe);
        alert.showAndWait();
    }
}
