package br.ueg.eventos.infrastructure.adapter.out.postgres;

import br.ueg.eventos.application.port.out.FrequenciaRepositoryPort;
import br.ueg.eventos.domain.model.MetodoFrequencia;
import br.ueg.eventos.domain.model.RegistroFrequencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FrequenciaRepositoryPostgres implements FrequenciaRepositoryPort {

    private final String url;
    private final String user;
    private final String password;

    public FrequenciaRepositoryPostgres(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public void salvar(RegistroFrequencia registro) {
        String sql = """
            INSERT INTO registros_frequencia (id, participante_id, atividade_id, responsavel_id, metodo, status, data_hora_registro)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, UUID.randomUUID().toString());
            stmt.setString(2, registro.getParticipante());
            stmt.setString(3, registro.getAtividade());
            stmt.setString(4, registro.getResponsavel());
            stmt.setString(5, registro.getMetodoFrequencia().name());
            stmt.setString(6, registro.getStatusFrequencia().name());
            stmt.setTimestamp(7, Timestamp.from(registro.getDataHoraExata().toInstant()));

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar registro de frequência: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RegistroFrequencia> buscarPorParticipanteEAtividade(String participante, String atividade) {
        String sql = "SELECT * FROM registros_frequencia WHERE participante_id = ? AND atividade_id = ?";
        List<RegistroFrequencia> lista = new ArrayList<>();

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, participante);
            stmt.setString(2, atividade);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFrequencia(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar frequência: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RegistroFrequencia> listarPorInscricaoId(String inscricaoId) {
        String sql = """
            SELECT rf.*
            FROM registros_frequencia rf
            JOIN inscricoes i ON i.usuario_id = rf.participante_id
            WHERE i.id = ?
            """;
        List<RegistroFrequencia> lista = new ArrayList<>();

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, inscricaoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFrequencia(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar frequência por inscrição: " + e.getMessage(), e);
        }
    }

    private RegistroFrequencia mapearFrequencia(ResultSet rs) throws SQLException {
        String metodo = rs.getString("metodo");
        if (MetodoFrequencia.MANUAL.name().equals(metodo)) {
            return RegistroFrequencia.registrarManual(
                    rs.getString("participante_id"),
                    rs.getString("atividade_id"),
                    rs.getString("responsavel_id") != null ? rs.getString("responsavel_id") : "SISTEMA"
            );
        }
        return RegistroFrequencia.registrarPorQRCode(
                rs.getString("participante_id"),
                rs.getString("atividade_id")
        );
    }
}
