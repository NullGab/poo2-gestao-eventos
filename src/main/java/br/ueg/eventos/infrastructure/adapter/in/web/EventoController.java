package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.CadastrarAtividadeDTO;
import br.ueg.eventos.application.dto.EventoDTO;
import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.dto.PublicarEventoDTO;
import br.ueg.eventos.application.dto.VincularPessoaAtividadeDTO;
import br.ueg.eventos.application.port.in.CadastrarAtividadePort;
import br.ueg.eventos.application.port.in.CriarEventoPort;
import br.ueg.eventos.application.port.in.ListarEventosPort;
import br.ueg.eventos.application.port.in.PublicarEventoPort;
import br.ueg.eventos.application.port.in.VincularPessoaAtividadePort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Evento;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;

public class EventoController {

    private final CriarEventoPort criarEventoPort;
    private final PublicarEventoPort publicarEventoPort;
    private final CadastrarAtividadePort cadastrarAtividadePort;
    private final ListarEventosPort listarEventosPort;
    private final VincularPessoaAtividadePort vincularPessoaAtividadePort;

    public EventoController(CriarEventoPort criarEventoPort,
                            PublicarEventoPort publicarEventoPort,
                            CadastrarAtividadePort cadastrarAtividadePort,
                            ListarEventosPort listarEventosPort,
                            VincularPessoaAtividadePort vincularPessoaAtividadePort) {
        this.criarEventoPort = criarEventoPort;
        this.publicarEventoPort = publicarEventoPort;
        this.cadastrarAtividadePort = cadastrarAtividadePort;
        this.listarEventosPort = listarEventosPort;
        this.vincularPessoaAtividadePort = vincularPessoaAtividadePort;
    }

    public void listar(Context ctx) {
        try {
            List<EventoResumoDTO> eventos = listarEventosPort.executar();
            ctx.status(200).json(eventos);
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao listar eventos: " + e.getMessage());
        }
    }

    public void criar(Context ctx) {
        try {
            EventoDTO dto = ctx.bodyAsClass(EventoDTO.class);
            Evento eventoCriado = criarEventoPort.executar(dto);

            ctx.status(201).json(Map.of(
                "mensagem", "Evento criado com sucesso!",
                "id", eventoCriado.getId()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao criar evento: " + e.getMessage());
        }
    }

    public void publicar(Context ctx) {
        try {
            String idEvento = ctx.pathParam("id");
            PublicarEventoDTO dto = ctx.bodyAsClass(PublicarEventoDTO.class);

            Evento eventoPublicado = publicarEventoPort.executar(idEvento, dto.getIdOrganizador());

            ctx.status(200).json(Map.of(
                "mensagem", "Evento publicado com sucesso!",
                "id", eventoPublicado.getId(),
                "status", eventoPublicado.getSituacao() != null ? eventoPublicado.getSituacao().name() : "PUBLICADO"
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao publicar evento: " + e.getMessage());
        }
    }

    public void cadastrarAtividade(Context ctx) {
        try {
            String idEvento = ctx.pathParam("id");
            CadastrarAtividadeDTO dto = ctx.bodyAsClass(CadastrarAtividadeDTO.class);

            Atividade atividadeCriada = cadastrarAtividadePort.executar(
                    idEvento,
                    dto.getTitulo(),
                    dto.getDescricao(),
                    dto.getTipo(),
                    dto.getDataInicio(),
                    dto.getDataFim(),
                    dto.getLocal()
            );

            ctx.status(201).json(Map.of(
                "mensagem", "Atividade cadastrada com sucesso!",
                "id", atividadeCriada.getId()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao cadastrar atividade: " + e.getMessage());
        }
    }

    public void vincularPessoaAtividade(Context ctx) {
        try {
            String idEvento = ctx.pathParam("idEvento");
            String idAtividade = ctx.pathParam("idAtividade");
            VincularPessoaAtividadeDTO dto = ctx.bodyAsClass(VincularPessoaAtividadeDTO.class);

            vincularPessoaAtividadePort.executar(
                    idEvento,
                    idAtividade,
                    dto.getIdUsuario(),
                    dto.getPapelNaAtividade(),
                    dto.getCargaHoraria()
            );

            ctx.status(200).json(Map.of("mensagem", "Pessoa vinculada à atividade com sucesso!"));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao vincular pessoa: " + e.getMessage());
        }
    }
}
