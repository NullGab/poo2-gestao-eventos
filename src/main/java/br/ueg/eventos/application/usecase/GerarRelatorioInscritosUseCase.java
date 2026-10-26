package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.GerarRelatorioInscritosPort;
import br.ueg.eventos.application.port.out.EventoRepositoryPort;
import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.RelatorioInscritos;
import java.time.ZonedDateTime;
import java.util.stream.Collectors;

public class GerarRelatorioInscritosUseCase implements GerarRelatorioInscritosPort {
    private final EventoRepositoryPort eventoRepository;
    private final InscricaoRepositoryPort inscricaoRepository;

    public GerarRelatorioInscritosUseCase(EventoRepositoryPort eventoRepository, InscricaoRepositoryPort inscricaoRepository) {
        this.eventoRepository = eventoRepository;
        this.inscricaoRepository = inscricaoRepository;
    }

    @Override
    public RelatorioInscritos executar(String eventoId) {
        var evento = eventoRepository.buscarPorId(eventoId)
                .orElseThrow(() -> new DomainRuleException("Evento não encontrado."));
        var inscritos = inscricaoRepository.listarPorEventoId(eventoId).stream().map(inscricao ->
                new RelatorioInscritos.Inscrito(
                        inscricao.getId(),
                        inscricao.getParticipante().getId(),
                        inscricao.getParticipante().getNome(),
                        inscricao.getParticipante().getEmail(),
                        inscricao.getSituacao(),
                        inscricao.getDataHoraRegistro()
                )).collect(Collectors.toList());
        return new RelatorioInscritos(eventoId, evento.getTitulo(), ZonedDateTime.now(), inscritos);
    }
}
