package br.ueg.eventos.application.dto;

import java.time.ZonedDateTime;

public class EventoResumoDTO {
    private String id;
    private String titulo;
    private String descricao;
    private String tipo;
    private String modalidade;
    private String endereco;
    private ZonedDateTime dataInicio;
    private ZonedDateTime dataFim;
    private String criador;

    public EventoResumoDTO() {}

    public EventoResumoDTO(String id, String titulo, String descricao, String tipo,
                           String modalidade, String endereco, ZonedDateTime dataInicio,
                           ZonedDateTime dataFim, String criador) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.tipo = tipo;
        this.modalidade = modalidade;
        this.endereco = endereco;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.criador = criador;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }

    public ZonedDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(ZonedDateTime dataInicio) { this.dataInicio = dataInicio; }

    public ZonedDateTime getDataFim() { return dataFim; }
    public void setDataFim(ZonedDateTime dataFim) { this.dataFim = dataFim; }

    public String getCriador() { return criador; }
    public void setCriador(String criador) { this.criador = criador; }
}
