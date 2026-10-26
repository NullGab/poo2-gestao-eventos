package br.ueg.eventos.domain.model;

import br.ueg.eventos.domain.exception.DomainRuleException;
import java.util.Collections;
import java.util.List;

public class Questionario {
    private final String id;
    private final String eventoId;
    private final String titulo;
    private final List<PerguntaQuestionario> perguntas;

    private Questionario(String id, String eventoId, String titulo, List<PerguntaQuestionario> perguntas) {
        if (titulo == null || titulo.isBlank()) {
            throw new DomainRuleException("O título do questionário é obrigatório.");
        }
        if (perguntas == null || perguntas.isEmpty()) {
            throw new DomainRuleException("O questionário deve possuir pelo menos uma pergunta.");
        }
        this.id = id;
        this.eventoId = eventoId;
        this.titulo = titulo;
        this.perguntas = List.copyOf(perguntas);
    }

    public static Questionario criar(String id, String eventoId, String titulo, List<PerguntaQuestionario> perguntas) {
        return new Questionario(id, eventoId, titulo, perguntas);
    }

    public String getId() { return id; }
    public String getEventoId() { return eventoId; }
    public String getTitulo() { return titulo; }
    public List<PerguntaQuestionario> getPerguntas() { return Collections.unmodifiableList(perguntas); }
}
