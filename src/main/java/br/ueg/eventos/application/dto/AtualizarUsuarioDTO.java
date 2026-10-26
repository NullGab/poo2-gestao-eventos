package br.ueg.eventos.application.dto;

public class AtualizarUsuarioDTO {
    private String nome;
    private String email;

    public AtualizarUsuarioDTO() {}

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
