package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.RegistrarFrequenciaQRCodePort;
import br.ueg.eventos.application.port.out.FrequenciaRepositoryPort;
import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.RegistroFrequencia;

import java.util.List;

public class RegistrarFrequenciaQRCodeUseCase implements RegistrarFrequenciaQRCodePort {

  private final FrequenciaRepositoryPort frequenciaRepository;
  private final InscricaoRepositoryPort inscricaoRepository;

  public RegistrarFrequenciaQRCodeUseCase(
      FrequenciaRepositoryPort frequenciaRepository,
      InscricaoRepositoryPort inscricaoRepository) {
    this.frequenciaRepository = frequenciaRepository;
    this.inscricaoRepository = inscricaoRepository;
  }

  @Override
  public void executar(String participante, String atividade) {
    List<String> inscritosNaAtividade = inscricaoRepository.buscarParticipantesPorAtividade(atividade);
    if (!inscritosNaAtividade.contains(participante)) {
      throw new DomainRuleException("Participante não possui inscrição confirmada nesta atividade.");
    }

    RegistroFrequencia registro = RegistroFrequencia.registrarPorQRCode(
        participante,
        atividade
    );

    frequenciaRepository.salvar(registro);
  }
}
