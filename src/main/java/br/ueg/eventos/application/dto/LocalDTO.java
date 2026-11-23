package br.ueg.eventos.application.dto;

public class LocalDTO {
    private String id;
    private String nome;
    private Integer capacidade;

    public LocalDTO() {}

    public LocalDTO(String id, String nome, Integer capacidade) {
        this.id = id;
        this.nome = nome;
        this.capacidade = capacidade;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }

    @Override
    public String toString() {
        return nome + (capacidade != null ? " (Cap: " + capacidade + ")" : "");
    }
}
