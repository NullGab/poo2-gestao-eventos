package br.ueg.eventos.application.dto;

import br.ueg.eventos.domain.model.PapelNaAtividade;

public class VincularPessoaAtividadeDTO {
    private String idUsuario;
    private PapelNaAtividade papelNaAtividade;
    private Integer cargaHoraria;

    public VincularPessoaAtividadeDTO() {}

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public PapelNaAtividade getPapelNaAtividade() { return papelNaAtividade; }
    public void setPapelNaAtividade(PapelNaAtividade papelNaAtividade) { this.papelNaAtividade = papelNaAtividade; }

    public Integer getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(Integer cargaHoraria) { this.cargaHoraria = cargaHoraria; }
}
