package br.ueg.eventos.application.port.out;

import br.ueg.eventos.domain.model.RespostaQuestionario;
import java.util.List;

public interface RespostaQuestionarioRepositoryPort {
    void salvar(RespostaQuestionario resposta);
    boolean existeResposta(String questionarioId, String inscricaoId);
    List<RespostaQuestionario> listarPorQuestionarioId(String questionarioId);
}
