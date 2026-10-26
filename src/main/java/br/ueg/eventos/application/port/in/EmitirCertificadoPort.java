package br.ueg.eventos.application.port.in;

import br.ueg.eventos.domain.model.Certificado;

public interface EmitirCertificadoPort {
    Certificado executar(String inscricaoId, Integer cargaHoraria);
}
