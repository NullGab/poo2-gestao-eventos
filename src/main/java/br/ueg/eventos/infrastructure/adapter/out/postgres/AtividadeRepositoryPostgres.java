package br.ueg.eventos.infrastructure.adapter.out.postgres;

import br.ueg.eventos.application.port.out.AtividadeRepositoryPort;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Local;
import br.ueg.eventos.domain.model.PoliticaFrequencia;
import br.ueg.eventos.domain.model.TipoAtividade;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.ZoneId;
import java.util.Optional;

public class AtividadeRepositoryPostgres implements AtividadeRepositoryPort {

    private final String url;
    private final String user;
    private final String password;
    private final PoliticaFrequencia politicaPadrao;

    public AtividadeRepositoryPostgres(String url, String user, String password, PoliticaFrequencia politicaPadrao) {
        this.url = url;
        this.user = user;
        this.password = password;
        this.politicaPadrao = politicaPadrao;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public PoliticaFrequencia buscarPoliticaPorAtividade(String atividadeId) {
        return politicaPadrao;
    }

    @Override
    public Optional<Atividade> buscarPorId(String id) {
        String sql = "SELECT * FROM atividades WHERE id = ?";
        ZoneId zone = ZoneId.systemDefault();

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Integer cap = rs.getObject("local_capacidade") != null ? rs.getInt("local_capacidade") : null;
                    Local local = new Local(
                            rs.getString("local_id"),
                            rs.getString("local_nome"),
                            cap
                    );
                    Atividade ativ = Atividade.criarNova(
                            rs.getString("id"),
                            rs.getString("titulo"),
                            rs.getString("descricao"),
                            TipoAtividade.valueOf(rs.getString("tipo")),
                            rs.getTimestamp("data_inicio").toInstant().atZone(zone),
                            rs.getTimestamp("data_fim").toInstant().atZone(zone),
                            local
                    );
                    return Optional.of(ativ);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar atividade por ID: " + e.getMessage(), e);
        }
    }
}
