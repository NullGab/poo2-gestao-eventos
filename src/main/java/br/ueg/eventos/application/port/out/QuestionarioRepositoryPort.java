package br.ueg.eventos.application.port.out;

import br.ueg.eventos.domain.model.Questionario;
import java.util.Optional;

public interface QuestionarioRepositoryPort {
    void salvar(Questionario questionario);
    Optional<Questionario> buscarPorId(String id);
}
