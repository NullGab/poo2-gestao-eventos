package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.AtividadeResumoDTO;
import br.ueg.eventos.application.dto.RealizarInscricaoDTO;
import br.ueg.eventos.application.dto.SelecionarAtividadeDTO;
import br.ueg.eventos.application.port.in.CancelarInscricaoPort;
import br.ueg.eventos.application.port.in.ConfirmarInscricaoPort;
import br.ueg.eventos.application.port.in.ConsultarAgendaPort;
import br.ueg.eventos.application.port.in.RealizarInscricaoPort;
import br.ueg.eventos.application.port.in.SelecionarAtividadePort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Inscricao;
import io.javalin.http.Context;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InscricaoController {

    private final RealizarInscricaoPort realizarInscricaoPort;
    private final ConfirmarInscricaoPort confirmarInscricaoPort;
    private final CancelarInscricaoPort cancelarInscricaoPort;
    private final SelecionarAtividadePort selecionarAtividadePort;
    private final ConsultarAgendaPort consultarAgendaPort;

    public InscricaoController(RealizarInscricaoPort realizarInscricaoPort,
                               ConfirmarInscricaoPort confirmarInscricaoPort,
                               CancelarInscricaoPort cancelarInscricaoPort,
                               SelecionarAtividadePort selecionarAtividadePort,
                               ConsultarAgendaPort consultarAgendaPort) {
        this.realizarInscricaoPort = realizarInscricaoPort;
        this.confirmarInscricaoPort = confirmarInscricaoPort;
        this.cancelarInscricaoPort = cancelarInscricaoPort;
        this.selecionarAtividadePort = selecionarAtividadePort;
        this.consultarAgendaPort = consultarAgendaPort;
    }

    public void realizarInscricao(Context ctx) {
        try {
            RealizarInscricaoDTO dto = ctx.bodyAsClass(RealizarInscricaoDTO.class);
            Inscricao inscricao = realizarInscricaoPort.executar(dto.getUsuarioId(), dto.getEventoId());

            ctx.status(201).json(Map.of(
                "mensagem", "Inscrição realizada com sucesso!",
                "id", inscricao.getId()
            ));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao realizar inscrição: " + e.getMessage());
        }
    }

    public void confirmar(Context ctx) {
        try {
            String idInscricao = ctx.pathParam("id");
            confirmarInscricaoPort.executar(idInscricao);
            ctx.status(200).json(Map.of("mensagem", "Inscrição confirmada com sucesso!"));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao confirmar inscrição: " + e.getMessage());
        }
    }

    public void cancelar(Context ctx) {
        try {
            String idInscricao = ctx.pathParam("id");
            cancelarInscricaoPort.executar(idInscricao);
            ctx.status(200).json(Map.of("mensagem", "Inscrição cancelada com sucesso!"));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao cancelar inscrição: " + e.getMessage());
        }
    }

    public void selecionarAtividade(Context ctx) {
        try {
            String idInscricao = ctx.pathParam("id");
            SelecionarAtividadeDTO dto = ctx.bodyAsClass(SelecionarAtividadeDTO.class);

            selecionarAtividadePort.executar(idInscricao, dto.getIdAtividade());
            ctx.status(200).json(Map.of("mensagem", "Atividade adicionada à sua agenda com sucesso!"));
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao selecionar atividade: " + e.getMessage());
        }
    }

    public void consultarAgenda(Context ctx) {
        try {
            String idInscricao = ctx.pathParam("id");
            List<Atividade> atividades = consultarAgendaPort.executar(idInscricao);

            List<AtividadeResumoDTO> response = atividades.stream()
                    .map(a -> new AtividadeResumoDTO(
                            a.getId(),
                            a.getTitulo(),
                            a.getDescricao(),
                            a.getTipo() != null ? a.getTipo().name() : "",
                            a.getDataInicio(),
                            a.getDataFim(),
                            a.getLocal() != null ? a.getLocal().getNome() : "A definir"
                    ))
                    .collect(Collectors.toList());

            ctx.status(200).json(response);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao consultar agenda: " + e.getMessage());
        }
    }
}
