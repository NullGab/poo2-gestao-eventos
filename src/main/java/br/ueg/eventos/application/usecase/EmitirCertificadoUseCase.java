package br.ueg.eventos.application.usecase;

import br.ueg.eventos.application.port.in.EmitirCertificadoPort;
import br.ueg.eventos.application.port.out.CertificadoRepositoryPort;
import br.ueg.eventos.application.port.out.FrequenciaRepositoryPort;
import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.domain.exception.DomainRuleException;
import br.ueg.eventos.domain.model.Certificado;
import br.ueg.eventos.domain.model.PoliticaFrequencia;

public class EmitirCertificadoUseCase implements EmitirCertificadoPort {
    private final InscricaoRepositoryPort inscricaoRepository;
    private final FrequenciaRepositoryPort frequenciaRepository;
    private final CertificadoRepositoryPort certificadoRepository;
    private final PoliticaFrequencia politicaFrequencia;

    public EmitirCertificadoUseCase(InscricaoRepositoryPort inscricaoRepository,
                                    FrequenciaRepositoryPort frequenciaRepository,
                                    CertificadoRepositoryPort certificadoRepository,
                                    PoliticaFrequencia politicaFrequencia) {
        this.inscricaoRepository = inscricaoRepository;
        this.frequenciaRepository = frequenciaRepository;
        this.certificadoRepository = certificadoRepository;
        this.politicaFrequencia = politicaFrequencia;
    }

    @Override
    public Certificado executar(String inscricaoId, Integer cargaHoraria) {
        var inscricao = inscricaoRepository.buscarPorId(inscricaoId)
                .orElseThrow(() -> new DomainRuleException("Inscrição não encontrada."));
        if (certificadoRepository.existePorInscricaoId(inscricaoId)) {
            throw new DomainRuleException("Já existe certificado emitido para esta inscrição.");
        }
        Certificado certificado = Certificado.emitir(inscricao, cargaHoraria);
        certificadoRepository.salvar(certificado);
        return certificado;
    }
}
