package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.ConsolidarResultadosPort;
import br.ueg.eventos.application.port.out.QuestionarioRepositoryPort;
import br.ueg.eventos.application.port.out.RespostaQuestionarioRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.ResultadoConsolidadoQuestionario;
import java.util.LinkedHashMap;
import java.util.Map;

public class ConsolidarResultadosUseCase implements ConsolidarResultadosPort {
    private final QuestionarioRepositoryPort questionarioRepository;
    private final RespostaQuestionarioRepositoryPort respostaRepository;

    public ConsolidarResultadosUseCase(QuestionarioRepositoryPort questionarioRepository,
                                       RespostaQuestionarioRepositoryPort respostaRepository) {
        this.questionarioRepository = questionarioRepository;
        this.respostaRepository = respostaRepository;
    }

    @Override
    public ResultadoConsolidadoQuestionario executar(String questionarioId) {
        var questionario = questionarioRepository.buscarPorId(questionarioId)
                .orElseThrow(() -> new DomainRuleException("Questionário não encontrado."));
        Map<String, Map<String, Long>> consolidado = new LinkedHashMap<>();
        questionario.getPerguntas().forEach(p -> consolidado.put(p.id(), new LinkedHashMap<>()));
        var respostas = respostaRepository.listarPorQuestionarioId(questionarioId);
        respostas.forEach(resposta -> resposta.getRespostas().forEach((perguntaId, valor) -> {
            if (valor != null && !valor.isBlank() && consolidado.containsKey(perguntaId)) {
                consolidado.get(perguntaId).merge(valor, 1L, Long::sum);
            }
        }));
        return new ResultadoConsolidadoQuestionario(questionarioId, respostas.size(), consolidado);
    }
}
