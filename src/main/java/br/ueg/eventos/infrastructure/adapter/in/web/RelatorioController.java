package br.ueg.eventos.infrastructure.adapter.in.web;

import br.ueg.eventos.application.dto.ItemRelatorioDTO;
import br.ueg.eventos.application.port.in.GerarRelatorioFrequenciaPort;
import br.ueg.eventos.application.port.in.GerarRelatorioInscritosPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.RelatorioInscritos;
import io.javalin.http.Context;

import java.util.List;

public class RelatorioController {

    private final GerarRelatorioFrequenciaPort gerarRelatorioFrequenciaPort;
    private final GerarRelatorioInscritosPort gerarRelatorioInscritosPort;

    public RelatorioController(GerarRelatorioFrequenciaPort gerarRelatorioFrequenciaPort,
                               GerarRelatorioInscritosPort gerarRelatorioInscritosPort) {
        this.gerarRelatorioFrequenciaPort = gerarRelatorioFrequenciaPort;
        this.gerarRelatorioInscritosPort = gerarRelatorioInscritosPort;
    }

    public void gerarRelatorioFrequencia(Context ctx) {
        try {
            String atividade = ctx.pathParam("atividade");
            List<ItemRelatorioDTO> relatorio = gerarRelatorioFrequenciaPort.executar(atividade);
            ctx.status(200).json(relatorio);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao gerar relatório de frequência: " + e.getMessage());
        }
    }

    public void gerarRelatorioInscritos(Context ctx) {
        try {
            String eventoId = ctx.pathParam("eventoId");
            RelatorioInscritos relatorio = gerarRelatorioInscritosPort.executar(eventoId);
            ctx.status(200).json(relatorio);
        } catch (IllegalArgumentException | DomainRuleException e) {
            ctx.status(400).result(e.getMessage());
        } catch (Exception e) {
            ctx.status(500).result("Erro interno ao gerar relatório de inscritos: " + e.getMessage());
        }
    }
}
