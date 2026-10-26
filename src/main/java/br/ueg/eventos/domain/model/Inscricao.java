package br.ueg.eventos.domain.model;

import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.util.validator.Validador;
import br.ueg.eventos.domain.util.validator.RegraTextoObrigatorio;
import br.ueg.eventos.domain.util.validator.RegraObjetoNaoNulo;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inscricao {

    private final String id;
    private final ZonedDateTime dataHoraRegistro;

    private Usuario participante;
    private Evento evento;
    private StatusInscricao situacao;

    private List<Atividade> atividadesSelecionadas;

    protected Inscricao(String id, Usuario participante, Evento evento) {
        Validador.avaliar(
            new RegraTextoObrigatorio(id, "O ID da inscricao nao pode ser vazio."),
            new RegraObjetoNaoNulo(participante, "Um usuario precisa estar vinculado a inscricao."),
            new RegraObjetoNaoNulo(evento, "Um evento precisa estar vinculado a inscricao.")
        );

        this.id = id;
        this.participante = participante;
        this.evento = evento;
        this.dataHoraRegistro = ZonedDateTime.now();
        this.situacao = StatusInscricao.PENDENTE;
        this.atividadesSelecionadas = new ArrayList<>();
    }

    private Inscricao(String id, Usuario participante, Evento evento,
                      ZonedDateTime dataHoraRegistro, StatusInscricao situacao,
                      List<Atividade> atividadesSelecionadas) {
        this.id = id;
        this.participante = participante;
        this.evento = evento;
        this.dataHoraRegistro = dataHoraRegistro != null ? dataHoraRegistro : ZonedDateTime.now();
        this.situacao = situacao != null ? situacao : StatusInscricao.PENDENTE;
        this.atividadesSelecionadas = atividadesSelecionadas != null
                ? new ArrayList<>(atividadesSelecionadas)
                : new ArrayList<>();
    }

    public static Inscricao criarNova(String id, Usuario participante, Evento evento) {
        return new Inscricao(id, participante, evento);
    }

    public static Inscricao reconstituir(String id, Usuario participante, Evento evento,
                                         ZonedDateTime dataHoraRegistro, StatusInscricao situacao,
                                         List<Atividade> atividadesSelecionadas) {
        return new Inscricao(id, participante, evento, dataHoraRegistro, situacao, atividadesSelecionadas);
    }

    public StatusInscricao getSituacao() {
        return this.situacao;
    }

    public List<Atividade> getAtividadesSelecionadas() {
        return Collections.unmodifiableList(this.atividadesSelecionadas);
    }

    public void cancelar() {
        if (this.situacao == StatusInscricao.CANCELADA) {
            throw new DomainRuleException("Esta inscrição já se encontra cancelada.");
        }
        this.situacao = StatusInscricao.CANCELADA;
    }

    public void confirmar() {
        this.situacao = StatusInscricao.CONFIRMADA;
    }

    public void adicionarAtividade(Atividade novaAtividade) {
        Validador.avaliar(new RegraObjetoNaoNulo(novaAtividade, "A atividade é obrigatória."));

        for (Atividade atual : atividadesSelecionadas) {
            if (atual.conflitaCom(novaAtividade)) {
                throw new DomainRuleException("Esta atividade conflita com outra já selecionada na sua agenda.");
            }
        }
        this.atividadesSelecionadas.add(novaAtividade);
    }

    public String getId() {
        return id;
    }

    public Usuario getParticipante() {
        return participante;
    }

    public Evento getEvento() {
        return evento;
    }

    public ZonedDateTime getDataHoraRegistro() {
        return dataHoraRegistro;
    }
}
