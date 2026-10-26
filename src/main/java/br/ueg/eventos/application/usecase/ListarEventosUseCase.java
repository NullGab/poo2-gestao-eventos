package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.dto.EventoResumoDTO;
import br.ueg.eventos.application.port.in.ListarEventosPort;
import br.ueg.eventos.application.port.out.EventoRepositoryPort;
import br.ueg.eventos.domain.model.Evento;

import java.util.List;
import java.util.stream.Collectors;

public class ListarEventosUseCase implements ListarEventosPort {

    private final EventoRepositoryPort eventoRepository;

    public ListarEventosUseCase(EventoRepositoryPort eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Override
    public List<EventoResumoDTO> executar() {
        List<Evento> eventos = eventoRepository.buscarTodos();

        return eventos.stream()
                .map(e -> new EventoResumoDTO(
                        e.getId(),
                        e.getTitulo(),
                        e.getDescricao(),
                        e.getTipo() != null ? e.getTipo().name() : "",
                        e.getModalidade() != null ? e.getModalidade().name() : "",
                        e.getEndereco(),
                        e.getDataInicio(),
                        e.getDataFim(),
                        e.getOrganizador() != null ? e.getOrganizador().getNome() : "Organização"
                ))
                .collect(Collectors.toList());
    }
}
