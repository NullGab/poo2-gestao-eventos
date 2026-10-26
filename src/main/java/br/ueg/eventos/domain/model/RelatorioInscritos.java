package br.ueg.eventos.domain.model;

import java.time.ZonedDateTime;
import java.util.List;

public class RelatorioInscritos {
    private final String eventoId;
    private final String eventoTitulo;
    private final ZonedDateTime geradoEm;
    private final List<Inscrito> inscritos;

    public RelatorioInscritos(String eventoId, String eventoTitulo, ZonedDateTime geradoEm, List<Inscrito> inscritos) {
        this.eventoId = eventoId;
        this.eventoTitulo = eventoTitulo;
        this.geradoEm = geradoEm;
        this.inscritos = inscritos;
    }

    public String getEventoId() { return eventoId; }
    public String getEventoTitulo() { return eventoTitulo; }
    public ZonedDateTime getGeradoEm() { return geradoEm; }
    public List<Inscrito> getInscritos() { return inscritos; }

    public static class Inscrito {
        private final String inscricaoId;
        private final String participanteId;
        private final String nome;
        private final String email;
        private final StatusInscricao situacao;
        private final ZonedDateTime dataHoraRegistro;

        public Inscrito(String inscricaoId, String participanteId, String nome, String email,
                        StatusInscricao situacao, ZonedDateTime dataHoraRegistro) {
            this.inscricaoId = inscricaoId;
            this.participanteId = participanteId;
            this.nome = nome;
            this.email = email;
            this.situacao = situacao;
            this.dataHoraRegistro = dataHoraRegistro;
        }

        public String getInscricaoId() { return inscricaoId; }
        public String getParticipanteId() { return participanteId; }
        public String getNome() { return nome; }
        public String getEmail() { return email; }
        public StatusInscricao getSituacao() { return situacao; }
        public ZonedDateTime getDataHoraRegistro() { return dataHoraRegistro; }
    }
}
