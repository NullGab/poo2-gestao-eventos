package br.ueg.eventos.application.dto;

import java.time.ZonedDateTime;

public class AtividadeResumoDTO {
    private String id;
    private String titulo;
    private String descricao;
    private String tipo;
    private ZonedDateTime dataHoraInicio;
    private ZonedDateTime dataHoraFim;
    private String local;

    public AtividadeResumoDTO() {}

    public AtividadeResumoDTO(String id, String titulo, String descricao, String tipo,
                              ZonedDateTime dataHoraInicio, ZonedDateTime dataHoraFim, String local) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipo = tipo;
        this.dataHoraInicio = dataHoraInicio;
        this.dataHoraFim = dataHoraFim;
        this.local = local;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public ZonedDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(ZonedDateTime dataHoraInicio) { this.dataHoraInicio = dataHoraInicio; }

    public ZonedDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(ZonedDateTime dataHoraFim) { this.dataHoraFim = dataHoraFim; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
}
