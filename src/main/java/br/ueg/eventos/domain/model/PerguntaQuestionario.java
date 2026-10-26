package br.ueg.eventos.domain.model;

import br.ueg.eventos.domain.exception.DomainRuleException;

public class PerguntaQuestionario {
    private final String id;
    private final String enunciado;

    public PerguntaQuestionario(String id, String enunciado) {
        if (id == null || id.isBlank()) {
            throw new DomainRuleException("O ID da pergunta é obrigatório.");
        }
        if (enunciado == null || enunciado.isBlank()) {
            throw new DomainRuleException("O texto da pergunta não pode ser vazio.");
        }
        this.id = id;
        this.enunciado = enunciado;
    }

    public String id() { return id; }
    public String getId() { return id; }
    public String getEnunciado() { return enunciado; }
}
