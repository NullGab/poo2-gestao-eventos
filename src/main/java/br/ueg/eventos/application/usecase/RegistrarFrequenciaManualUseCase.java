package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.RegistrarFrequenciaManualPort;
import br.ueg.eventos.application.port.out.FrequenciaRepositoryPort;
import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.RegistroFrequencia;

import java.util.List;

public class RegistrarFrequenciaManualUseCase implements RegistrarFrequenciaManualPort {

  private final FrequenciaRepositoryPort frequenciaRepository;
  private final InscricaoRepositoryPort inscricaoRepository;

  public RegistrarFrequenciaManualUseCase(
      FrequenciaRepositoryPort frequenciaRepository,
      InscricaoRepositoryPort inscricaoRepository) {
    this.frequenciaRepository = frequenciaRepository;
    this.inscricaoRepository = inscricaoRepository;
  }

  @Override
  public void executar(String participante, String atividade, String responsavel) {
    List<String> inscritosNaAtividade = inscricaoRepository.buscarParticipantesPorAtividade(atividade);
    if (!inscritosNaAtividade.contains(participante)) {
      throw new DomainRuleException("Participante não possui inscrição confirmada nesta atividade.");
    }

    RegistroFrequencia registro = RegistroFrequencia.registrarManual(
        participante,
        atividade,
        responsavel
    );

    frequenciaRepository.salvar(registro);
  }
}
