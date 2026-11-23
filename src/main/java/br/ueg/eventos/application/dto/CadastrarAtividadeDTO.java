package br.ueg.eventos.application.dto;

import br.ueg.eventos.domain.model.Local;
import br.ueg.eventos.domain.model.TipoAtividade;
import java.time.ZonedDateTime;
import java.util.UUID;

public class CadastrarAtividadeDTO {
    private String titulo;
    private String descricao;
    private TipoAtividade tipo;
    private ZonedDateTime dataInicio;
    private ZonedDateTime dataFim;

    // Campos planos para desserializar o Local sem precisar de construtor vazio em Local.java
    private String localId;
    private String localNome;
    private Integer localCapacidade;

    public CadastrarAtividadeDTO() {}

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public TipoAtividade getTipo() { return tipo; }
    public void setTipo(TipoAtividade tipo) { this.tipo = tipo; }

    public ZonedDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(ZonedDateTime dataInicio) { this.dataInicio = dataInicio; }

    public ZonedDateTime getDataFim() { return dataFim; }
    public void setDataFim(ZonedDateTime dataFim) { this.dataFim = dataFim; }

    public String getLocalId() { return localId; }
    public void setLocalId(String localId) { this.localId = localId; }

    public String getLocalNome() { return localNome; }
    public void setLocalNome(String localNome) { this.localNome = localNome; }

    public Integer getLocalCapacidade() { return localCapacidade; }
    public void setLocalCapacidade(Integer localCapacidade) { this.localCapacidade = localCapacidade; }

    // Reconstrói o Value Object / Entidade Local respeitando o construtor de domínio
    public Local getLocal() {
        String idValido = (localId != null && !localId.isBlank()) ? localId : UUID.randomUUID().toString();
        return new Local(idValido, localNome, localCapacidade);
    }
}
