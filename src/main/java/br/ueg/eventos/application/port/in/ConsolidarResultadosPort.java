package br.ueg.eventos.application.port.in;

import br.ueg.eventos.domain.model.ResultadoConsolidadoQuestionario;

public interface ConsolidarResultadosPort {
    ResultadoConsolidadoQuestionario executar(String questionarioId);
}
