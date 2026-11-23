package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.AtualizarUsuarioDTO;
import br.ueg.eventos.application.dto.DesignarPapelDTO;
import br.ueg.eventos.application.dto.LoginDTO;
import br.ueg.eventos.application.dto.RegistrarUsuarioDTO;
import br.ueg.eventos.application.dto.UsuarioResponseDTO;
import br.ueg.eventos.application.port.in.AtualizarDadosUsuarioPort;
import br.ueg.eventos.application.port.in.AutenticarUsuarioPort;
import br.ueg.eventos.application.port.in.RegistrarUsuarioPort;
import br.ueg.eventos.application.port.out.UsuarioRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import br.ueg.eventos.domain.model.Usuario;
import io.javalin.http.Context;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class UsuarioController {

    private final RegistrarUsuarioPort registrarUsuarioPort;
    private final AutenticarUsuarioPort autenticarUsuarioPort;
    private final AtualizarDadosUsuarioPort atualizarDadosUsuarioPort;
    private final UsuarioRepositoryPort usuarioRepository;

    public UsuarioController(RegistrarUsuarioPort registrarUsuarioPort,
                             AutenticarUsuarioPort autenticarUsuarioPort,
                             AtualizarDadosUsuarioPort atualizarDadosUsuarioPort,
                             UsuarioRepositoryPort usuarioRepository) {
        this.registrarUsuarioPort = registrarUsuarioPort;
        this.autenticarUsuarioPort = autenticarUsuarioPort;
        this.atualizarDadosUsuarioPort = atualizarDadosUsuarioPort;
        this.usuarioRepository = usuarioRepository;
    }

    public UsuarioController(RegistrarUsuarioPort registrarUsuarioPort,
                             AutenticarUsuarioPort autenticarUsuarioPort,
                             AtualizarDadosUsuarioPort atualizarDadosUsuarioPort) {
        this(registrarUsuarioPort, autenticarUsuarioPort, atualizarDadosUsuarioPort, null);
    }

    public static int nivelHierarquico(FuncaoUsuario funcao) {
        if (funcao == null) return 0;
        return switch (funcao) {
            case ADMINISTRADOR -> 4;
            case ORGANIZADOR -> 3;
            case PARTICIPANTE -> 2;
            case OUVINTE -> 1;
        };
    }

    private FuncaoUsuario obterMaiorFuncao(Usuario usuario) {
        if (usuario.possuiFuncao(FuncaoUsuario.ADMINISTRADOR)) return FuncaoUsuario.ADMINISTRADOR;
        if (usuario.possuiFuncao(FuncaoUsuario.ORGANIZADOR)) return FuncaoUsuario.ORGANIZADOR;
        if (usuario.possuiFuncao(FuncaoUsuario.PARTICIPANTE)) return FuncaoUsuario.PARTICIPANTE;
        return FuncaoUsuario.OUVINTE;
    }

    public void listarTodos(Context ctx) {
        try {
            if (usuarioRepository == null) {
                ctx.status(200).json(List.of());
                return;
            }
            List<UsuarioResponseDTO> lista = usuarioRepository.listarTodos().stream()
                    .map(u -> new UsuarioResponseDTO(
                            u.getId(),
                            u.getNome(),
                            u.getEmail(),
                            obterMaiorFuncao(u).name()
                    ))
                    .collect(Collectors.toList());
            ctx.status(200).json(lista);
        } catch (Exception e) {
            ctx.status(500).result("Erro ao listar usuários: " + e.getMessage());
        }
    }

    public void registrar(Context ctx) {
        try {
            RegistrarUsuarioDTO dto = ctx.bodyAsClass(RegistrarUsuarioDTO.class);
            String novoId = UUID.randomUUID().toString();

            // Se ainda não houver nenhum usuário no banco, o primeiro se torna ADMINISTRADOR (Bootstrap)
            boolean primeiroDoSistema = usuarioRepository != null && usuarioRepository.listarTodos().isEmpty();

            registrarUsuarioPort.executar(
                    novoId,
                    dto.getNome(),
                    dto.getEmail(),
                    dto.getSenha()
            );

            String papelInicial = FuncaoUsuario.PARTICIPANTE.name();
            if (primeiroDoSistema && usuarioRepository != null) {
                Usuario u = usuarioRepository.buscarPorId(novoId).orElse(null);
                if (u != null) {
                    u.atribuiFuncao(FuncaoUsuario.ADMINISTRADOR);
                    usuarioRepository.salvar(u);
                    papelInicial = FuncaoUsuario.ADMINISTRADOR.name();
                }
            }

            UsuarioResponseDTO response = new UsuarioResponseDTO(
                    novoId,
                    dto.getNome(),
                    dto.getEmail(),
                    papelInicial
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
                    obterMaiorFuncao(usuario).name()
            );

            ctx.status(200).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(401).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao realizar login: " + e.getMessage());
        }
    }

    public void designarPapel(Context ctx) {
        try {
            if (usuarioRepository == null) {
                throw new DomainRuleException("Repositório de usuários não configurado.");
            }
            String idAlvo = ctx.pathParam("id");
            DesignarPapelDTO dto = ctx.bodyAsClass(DesignarPapelDTO.class);

            Usuario aprovador = usuarioRepository.buscarPorId(dto.getAprovadorId())
                    .orElseThrow(() -> new DomainRuleException("Aprovador não encontrado."));
            Usuario alvo = usuarioRepository.buscarPorId(idAlvo)
                    .orElseThrow(() -> new DomainRuleException("Usuário alvo não encontrado."));

            FuncaoUsuario papelAprovador = obterMaiorFuncao(aprovador);
            FuncaoUsuario novoPapel = FuncaoUsuario.valueOf(dto.getNovoPapel());

            if (nivelHierarquico(papelAprovador) < nivelHierarquico(FuncaoUsuario.ORGANIZADOR)) {
                throw new DomainRuleException("Apenas Organizadores ou Administradores podem aprovar e designar papéis.");
            }

            if (nivelHierarquico(novoPapel) > nivelHierarquico(papelAprovador)) {
                throw new DomainRuleException("Permissão negada: seu papel (" + papelAprovador
                        + ") não pode designar um papel superior (" + novoPapel + ").");
            }

            // Atualiza os papéis do usuário alvo respeitando a hierarquia
            if (novoPapel != FuncaoUsuario.ADMINISTRADOR && alvo.possuiFuncao(FuncaoUsuario.ADMINISTRADOR)) {
                if (papelAprovador != FuncaoUsuario.ADMINISTRADOR) {
                    throw new DomainRuleException("Você não pode alterar o papel de um Administrador.");
                }
                alvo.removerFuncao(FuncaoUsuario.ADMINISTRADOR);
            }
            if (novoPapel != FuncaoUsuario.ORGANIZADOR && alvo.possuiFuncao(FuncaoUsuario.ORGANIZADOR)) {
                alvo.removerFuncao(FuncaoUsuario.ORGANIZADOR);
            }
            alvo.atribuiFuncao(novoPapel);

            usuarioRepository.salvar(alvo);

            ctx.status(200).json(new UsuarioResponseDTO(
                    alvo.getId(),
                    alvo.getNome(),
                    alvo.getEmail(),
                    obterMaiorFuncao(alvo).name()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao designar papel: " + e.getMessage());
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
                    obterMaiorFuncao(usuarioAtualizado).name()
            );

            ctx.status(200).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao atualizar usuário: " + e.getMessage());
        }
    }
}
