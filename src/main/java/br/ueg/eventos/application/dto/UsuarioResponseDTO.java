package br.ueg.eventos.application.dto;

public class UsuarioResponseDTO {
    private String id;
    private String nome;
    private String email;
    private String funcao;

    public UsuarioResponseDTO() {}

    public UsuarioResponseDTO(String id, String nome, String email, String funcao) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.funcao = funcao;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFuncao() { return funcao; }
    public void setFuncao(String funcao) { this.funcao = funcao; }
}
