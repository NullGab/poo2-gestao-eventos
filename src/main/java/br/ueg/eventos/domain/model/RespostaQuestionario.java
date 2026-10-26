package br.ueg.eventos.domain.model;

import br.ueg.eventos.domain.exception.DomainRuleException;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

public class RespostaQuestionario {
    private final String id;
    private final String questionarioId;
    private final String inscricaoId;
    private final Map<String, String> respostas;

    private RespostaQuestionario(String id, String questionarioId, String inscricaoId, Map<String, String> respostas) {
        this.id = id;
        this.questionarioId = questionarioId;
        this.inscricaoId = inscricaoId;
        this.respostas = Map.copyOf(respostas);
    }

    public static RespostaQuestionario registrar(Questionario questionario, String inscricaoId, Map<String, String> respostas) {
        if (respostas == null || respostas.isEmpty()) {
            throw new DomainRuleException("As respostas não podem estar vazias.");
        }
        return new RespostaQuestionario(UUID.randomUUID().toString(), questionario.getId(), inscricaoId, respostas);
    }

    public String getId() { return id; }
    public String getQuestionarioId() { return questionarioId; }
    public String getInscricaoId() { return inscricaoId; }
    public Map<String, String> getRespostas() { return Collections.unmodifiableMap(respostas); }
}
