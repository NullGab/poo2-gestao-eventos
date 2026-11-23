package br.ueg.eventos.infrastructure.adapter.out.postgres;

import br.ueg.eventos.application.port.out.UsuarioRepositoryPort;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import br.ueg.eventos.domain.model.Usuario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioRepositoryPostgres implements UsuarioRepositoryPort {

    private final String url;
    private final String user;
    private final String password;

    public UsuarioRepositoryPostgres(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Optional<Usuario> buscarPorId(String id) {
        String sql = "SELECT id, nome, email, senha_hash, funcao FROM usuarios WHERE id = ?";
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT id, nome, email, senha_hash, funcao FROM usuarios WHERE email = ?";
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por e-mail: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT id, nome, email, senha_hash, funcao FROM usuarios ORDER BY nome ASC";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuários: " + e.getMessage(), e);
        }
    }

    @Override
    public Usuario salvar(Usuario usuario) {
        String sql = """
            INSERT INTO usuarios (id, nome, email, senha_hash, funcao)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                nome = EXCLUDED.nome,
                email = EXCLUDED.email,
                senha_hash = EXCLUDED.senha_hash,
                funcao = EXCLUDED.funcao
            """;

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, usuario.getId());
            stmt.setString(2, usuario.getNome());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getSenhaHash());
            stmt.setString(5, extrairFuncaoPrincipal(usuario));

            stmt.executeUpdate();
            return usuario;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário no banco de dados: " + e.getMessage(), e);
        }
    }

    private String extrairFuncaoPrincipal(Usuario usuario) {
        if (usuario.possuiFuncao(FuncaoUsuario.ADMINISTRADOR)) return FuncaoUsuario.ADMINISTRADOR.name();
        if (usuario.possuiFuncao(FuncaoUsuario.ORGANIZADOR)) return FuncaoUsuario.ORGANIZADOR.name();
        if (usuario.possuiFuncao(FuncaoUsuario.OUVINTE) && !usuario.possuiFuncao(FuncaoUsuario.PARTICIPANTE)) {
            return FuncaoUsuario.OUVINTE.name();
        }
        return FuncaoUsuario.PARTICIPANTE.name();
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = Usuario.registrarNovo(
                rs.getString("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("senha_hash")
        );
        String funcaoStr = rs.getString("funcao");
        if (funcaoStr != null && !funcaoStr.isBlank()) {
            u.atribuiFuncao(FuncaoUsuario.valueOf(funcaoStr));
        }
        return u;
    }
}
