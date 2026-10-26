package br.ueg.eventos.application.dto;

public class RealizarInscricaoDTO {
    private String usuarioId;
    private String eventoId;

    public RealizarInscricaoDTO() {}

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getEventoId() { return eventoId; }
    public void setEventoId(String eventoId) { this.eventoId = eventoId; }
}
