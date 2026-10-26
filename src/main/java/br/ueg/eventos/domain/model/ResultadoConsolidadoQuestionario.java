package br.ueg.eventos.domain.model;

import java.util.Map;

public class ResultadoConsolidadoQuestionario {
    private final String questionarioId;
    private final int totalRespostas;
    private final Map<String, Map<String, Long>> consolidado;

    public ResultadoConsolidadoQuestionario(String questionarioId, int totalRespostas, Map<String, Map<String, Long>> consolidado) {
        this.questionarioId = questionarioId;
        this.totalRespostas = totalRespostas;
        this.consolidado = consolidado;
    }

    public String getQuestionarioId() { return questionarioId; }
    public int getTotalRespostas() { return totalRespostas; }
    public Map<String, Map<String, Long>> getConsolidado() { return consolidado; }
}
