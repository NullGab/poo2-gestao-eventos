package br.ueg.eventos.application.port.in;

import br.ueg.eventos.domain.model.RespostaQuestionario;
import java.util.Map;

public interface ResponderQuestionarioPort {
    RespostaQuestionario executar(String questionarioId, String inscricaoId, Map<String, String> respostas);
}
