package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.ResponderQuestionarioPort;
import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.application.port.out.QuestionarioRepositoryPort;
import br.ueg.eventos.application.port.out.RespostaQuestionarioRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.Inscricao;
import br.ueg.eventos.domain.model.Questionario;
import br.ueg.eventos.domain.model.RespostaQuestionario;
import br.ueg.eventos.domain.model.StatusInscricao;
import java.util.Map;

public class ResponderQuestionarioUseCase implements ResponderQuestionarioPort {
    private final QuestionarioRepositoryPort questionarioRepository;
    private final InscricaoRepositoryPort inscricaoRepository;
    private final RespostaQuestionarioRepositoryPort respostaRepository;

    public ResponderQuestionarioUseCase(QuestionarioRepositoryPort questionarioRepository,
                                        InscricaoRepositoryPort inscricaoRepository,
                                        RespostaQuestionarioRepositoryPort respostaRepository) {
        this.questionarioRepository = questionarioRepository;
        this.inscricaoRepository = inscricaoRepository;
        this.respostaRepository = respostaRepository;
    }

    @Override
    public RespostaQuestionario executar(String questionarioId, String inscricaoId, Map<String, String> respostas) {
        Questionario questionario = questionarioRepository.buscarPorId(questionarioId)
                .orElseThrow(() -> new DomainRuleException("Questionário não encontrado."));
        Inscricao inscricao = inscricaoRepository.buscarPorId(inscricaoId)
                .orElseThrow(() -> new DomainRuleException("Inscrição não encontrada."));
        if (!questionario.getEventoId().equals(inscricao.getEvento().getId())) {
            throw new DomainRuleException("A inscrição não pertence ao evento do questionário.");
        }
        if (inscricao.getSituacao() != StatusInscricao.CONFIRMADA) {
            throw new DomainRuleException("Apenas participantes com inscrição confirmada podem responder.");
        }
        if (respostaRepository.existeResposta(questionarioId, inscricaoId)) {
            throw new DomainRuleException("Esta inscrição já respondeu ao questionário.");
        }
        RespostaQuestionario resposta = RespostaQuestionario.registrar(questionario, inscricaoId, respostas);
        respostaRepository.salvar(resposta);
        return resposta;
    }
}
