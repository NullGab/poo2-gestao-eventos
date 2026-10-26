package br.ueg.eventos.application.port.in;

import br.ueg.eventos.domain.model.RelatorioInscritos;

public interface GerarRelatorioInscritosPort {
    RelatorioInscritos executar(String eventoId);
}
