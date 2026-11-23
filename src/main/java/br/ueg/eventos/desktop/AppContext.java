package br.ueg.eventos.desktop;

import br.ueg.eventos.application.dto.AtividadeResumoDTO;
import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.function.BiConsumer;

public class AppContext {

    private final ApiClient api;
    private final String apiUrl;

    private final ObjectProperty<UsuarioResponseDTO> organizadorLogado = new SimpleObjectProperty<>();
    private final ObjectProperty<EventoResumoDTO> eventoAtivo = new SimpleObjectProperty<>();

    private final ObservableList<EventoResumoDTO> listaEventosGlobal = FXCollections.observableArrayList();
    private final ObservableList<AtividadeResumoDTO> listaAtividadesDoEvento = FXCollections.observableArrayList();
    private final ObservableList<UsuarioResponseDTO> listaUsuariosGlobal = FXCollections.observableArrayList();

    private BiConsumer<String, Boolean> notificadorBanner;

    public AppContext(String apiUrl) {
        this.apiUrl = apiUrl;
        this.api = new ApiClient(apiUrl);

        this.eventoAtivo.addListener((obs, oldEv, newEv) -> recarregarAtividadesDoEventoAtivo());
    }

    public ApiClient getApi() { return api; }
    public String getApiUrl() { return apiUrl; }

    public ObjectProperty<UsuarioResponseDTO> organizadorLogadoProperty() { return organizadorLogado; }
    public UsuarioResponseDTO getOrganizadorLogado() { return organizadorLogado.get(); }
    public void setOrganizadorLogado(UsuarioResponseDTO u) { this.organizadorLogado.set(u); }

    public ObjectProperty<EventoResumoDTO> eventoAtivoProperty() { return eventoAtivo; }
    public EventoResumoDTO getEventoAtivo() { return eventoAtivo.get(); }
    public void setEventoAtivo(EventoResumoDTO e) { this.eventoAtivo.set(e); }

    public ObservableList<EventoResumoDTO> getListaEventosGlobal() { return listaEventosGlobal; }
    public ObservableList<AtividadeResumoDTO> getListaAtividadesDoEvento() { return listaAtividadesDoEvento; }
    public ObservableList<UsuarioResponseDTO> getListaUsuariosGlobal() { return listaUsuariosGlobal; }

    public void recarregarAtividadesDoEventoAtivo() {
        EventoResumoDTO ev = getEventoAtivo();
        if (ev == null) {
            listaAtividadesDoEvento.clear();
            return;
        }
        try {
            String json = api.get("/api/eventos/" + ev.getId() + "/atividades");
            List<AtividadeResumoDTO> lista = api.fromJsonList(json, AtividadeResumoDTO.class);
            listaAtividadesDoEvento.setAll(lista);
        } catch (Exception ignored) {
            listaAtividadesDoEvento.clear();
        }
    }

    public void recarregarUsuariosGlobal() {
        try {
            String json = api.get("/api/usuarios");
            List<UsuarioResponseDTO> lista = api.fromJsonList(json, UsuarioResponseDTO.class);
            listaUsuariosGlobal.setAll(lista);
        } catch (Exception ignored) {
        }
    }

    public void setNotificadorBanner(BiConsumer<String, Boolean> notificadorBanner) {
        this.notificadorBanner = notificadorBanner;
    }

    public void notificarSucesso(String mensagem) {
        if (notificadorBanner != null) {
            notificadorBanner.accept(mensagem, true);
        }
    }

    public void notificarErro(String mensagem) {
        if (notificadorBanner != null) {
            notificadorBanner.accept(mensagem, false);
        }
    }
}
