package br.ueg.eventos.application.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SelecionarAtividadeDTO {

  @JsonAlias({"atividadeId", "atividade_id"})
  private String idAtividade;

  public SelecionarAtividadeDTO() {
  }

  public SelecionarAtividadeDTO(String idAtividade) {
    this.idAtividade = idAtividade;
  }

  public String getIdAtividade() {
    return idAtividade;
  }

  public void setIdAtividade(String idAtividade) {
    this.idAtividade = idAtividade;
  }
}
