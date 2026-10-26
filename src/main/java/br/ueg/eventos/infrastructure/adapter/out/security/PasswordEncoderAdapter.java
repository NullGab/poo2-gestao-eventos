package br.ueg.eventos.infrastructure.adapter.out.security;

import br.ueg.eventos.application.port.out.PasswordEncoderPort;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class PasswordEncoderAdapter implements PasswordEncoderPort {

    @Override
    public String encode(String senhaLimpa) {
        if (senhaLimpa == null) {
            throw new IllegalArgumentException("A senha não pode ser nula.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(senhaLimpa.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao inicializar algoritmo SHA-256", e);
        }
    }

    @Override
    public boolean matches(String senhaPura, String senhaHash) {
        if (senhaPura == null || senhaHash == null) {
            return false;
        }
        return encode(senhaPura).equals(senhaHash);
    }
}
