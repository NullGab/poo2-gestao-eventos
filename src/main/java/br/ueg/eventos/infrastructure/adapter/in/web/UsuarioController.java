package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.AtualizarUsuarioDTO;
import br.ueg.eventos.application.dto.LoginDTO;
import br.ueg.eventos.application.dto.RegistrarUsuarioDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.application.port.in.AtualizarDadosUsuarioPort;
import br.ueg.eventos.application.port.in.AutenticarUsuarioPort;
import br.ueg.eventos.application.port.in.RegistrarUsuarioPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import br.ueg.eventos.domain.model.Usuario;
import io.javalin.http.Context;

import java.util.UUID;

public class UsuarioController {

    private final RegistrarUsuarioPort registrarUsuarioPort;
    private final AutenticarUsuarioPort autenticarUsuarioPort;
    private final AtualizarDadosUsuarioPort atualizarDadosUsuarioPort;

    public UsuarioController(RegistrarUsuarioPort registrarUsuarioPort,
                             AutenticarUsuarioPort autenticarUsuarioPort,
                             AtualizarDadosUsuarioPort atualizarDadosUsuarioPort) {
        this.registrarUsuarioPort = registrarUsuarioPort;
        this.autenticarUsuarioPort = autenticarUsuarioPort;
        this.atualizarDadosUsuarioPort = atualizarDadosUsuarioPort;
    }

    private String extrairFuncaoPrincipal(Usuario usuario) {
        if (usuario.getFuncoes() == null || usuario.getFuncoes().isEmpty()) {
            return FuncaoUsuario.PARTICIPANTE.name();
        }
        if (usuario.possuiFuncao(FuncaoUsuario.ADMINISTRADOR)) {
            return FuncaoUsuario.ADMINISTRADOR.name();
        }
        if (usuario.possuiFuncao(FuncaoUsuario.ORGANIZADOR)) {
            return FuncaoUsuario.ORGANIZADOR.name();
        }
        return usuario.getFuncoes().iterator().next().name();
    }

    public void registrar(Context ctx) {
        try {
            RegistrarUsuarioDTO dto = ctx.bodyAsClass(RegistrarUsuarioDTO.class);
            String novoId = UUID.randomUUID().toString();

            registrarUsuarioPort.executar(
                    novoId,
                    dto.getNome(),
                    dto.getEmail(),
                    dto.getSenha()
            );

            UsuarioResponseDTO response = new UsuarioResponseDTO(
                    novoId,
                    dto.getNome(),
                    dto.getEmail(),
                    FuncaoUsuario.PARTICIPANTE.name()
            );

            ctx.status(201).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao registrar usuário: " + e.getMessage());
        }
    }

    public void login(Context ctx) {
        try {
            LoginDTO dto = ctx.bodyAsClass(LoginDTO.class);

            Usuario usuario = autenticarUsuarioPort.executar(
                    dto.getEmail(),
                    dto.getSenha()
            );

            UsuarioResponseDTO response = new UsuarioResponseDTO(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    extrairFuncaoPrincipal(usuario)
            );

            ctx.status(200).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(401).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao realizar login: " + e.getMessage());
        }
    }

    public void atualizar(Context ctx) {
        try {
            String idUsuario = ctx.pathParam("id");
            AtualizarUsuarioDTO dto = ctx.bodyAsClass(AtualizarUsuarioDTO.class);

            Usuario usuarioAtualizado = atualizarDadosUsuarioPort.executar(
                    idUsuario,
                    dto.getNome(),
                    dto.getEmail()
            );

            UsuarioResponseDTO response = new UsuarioResponseDTO(
                    usuarioAtualizado.getId(),
                    usuarioAtualizado.getNome(),
                    usuarioAtualizado.getEmail(),
                    extrairFuncaoPrincipal(usuarioAtualizado)
            );

            ctx.status(200).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao atualizar usuário: " + e.getMessage());
        }
    }
}
