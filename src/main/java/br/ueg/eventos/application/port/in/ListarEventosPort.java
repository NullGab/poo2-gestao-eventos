package br.ueg.eventos.application.port.in;

import br.ueg.eventos.application.dto.EventoResumoDTO;
import java.util.List;

public interface ListarEventosPort {
    List<EventoResumoDTO> executar();
}
