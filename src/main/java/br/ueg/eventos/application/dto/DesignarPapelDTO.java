package br.ueg.eventos.application.dto;

public class DesignarPapelDTO {
    private String aprovadorId;
    private String novoPapel;

    public DesignarPapelDTO() {}

    public DesignarPapelDTO(String aprovadorId, String novoPapel) {
        this.aprovadorId = aprovadorId;
        this.novoPapel = novoPapel;
    }

    public String getAprovadorId() { return aprovadorId; }
    public void setAprovadorId(String aprovadorId) { this.aprovadorId = aprovadorId; }

    public String getNovoPapel() { return novoPapel; }
    public void setNovoPapel(String novoPapel) { this.novoPapel = novoPapel; }
}
