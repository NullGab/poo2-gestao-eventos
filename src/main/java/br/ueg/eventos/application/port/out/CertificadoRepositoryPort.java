package br.ueg.eventos.application.port.out;

import br.ueg.eventos.domain.model.Certificado;

public interface CertificadoRepositoryPort {
    void salvar(Certificado certificado);
    boolean existePorInscricaoId(String inscricaoId);
}
