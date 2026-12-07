package br.ueg.eventos.infrastructure.adapter.out.postgres;

import br.ueg.eventos.application.port.out.InscricaoRepositoryPort;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Evento;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import br.ueg.eventos.domain.model.Inscricao;
import br.ueg.eventos.domain.model.Local;
import br.ueg.eventos.domain.model.ModalidadeEvento;
import br.ueg.eventos.domain.model.StatusInscricao;
import br.ueg.eventos.domain.model.TipoAtividade;
import br.ueg.eventos.domain.model.TipoEvento;
import br.ueg.eventos.domain.model.Usuario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InscricaoRepositoryPostgres implements InscricaoRepositoryPort {

    private final String url;
    private final String user;
    private final String password;

    public InscricaoRepositoryPostgres(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public void salvar(Inscricao inscricao) {
        String sql = "INSERT INTO inscricoes (id, usuario_id, evento_id, status, data_hora_registro) VALUES (?, ?, ?, ?, ?)";

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, inscricao.getId());
            stmt.setString(2, inscricao.getParticipante().getId());
            stmt.setString(3, inscricao.getEvento().getId());
            stmt.setString(4, inscricao.getSituacao().name());
            stmt.setTimestamp(5, Timestamp.from(
                    inscricao.getDataHoraRegistro() != null
                            ? inscricao.getDataHoraRegistro().toInstant()
                            : ZonedDateTime.now().toInstant()
            ));

            stmt.executeUpdate();
            salvarAtividadesDaAgenda(conex, inscricao);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar inscrição no banco de dados: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeInscricaoParaEvento(String usuarioId, String eventoId) {
        String sql = "SELECT 1 FROM inscricoes WHERE usuario_id = ? AND evento_id = ? AND status <> 'CANCELADA'";

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, usuarioId);
            stmt.setString(2, eventoId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao verificar existência de inscrição: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Inscricao> buscarPorId(String idInscricao) {
        String sql = """
            SELECT i.id AS insc_id, i.status AS insc_status, i.data_hora_registro AS insc_data,
                   u.id AS usu_id, u.nome AS usu_nome, u.email AS usu_email, u.senha_hash AS usu_senha, u.funcao AS usu_funcao,
                   e.id AS ev_id, e.titulo AS ev_titulo, e.descricao AS ev_desc, e.tipo AS ev_tipo,
                   e.modalidade AS ev_mod, e.endereco AS ev_end, e.data_inicio AS ev_ini, e.data_fim AS ev_fim, e.status AS ev_status,
                   org.id AS org_id, org.nome AS org_nome, org.email AS org_email, org.senha_hash AS org_senha, org.funcao AS org_funcao
            FROM inscricoes i
            JOIN usuarios u ON u.id = i.usuario_id
            JOIN eventos e ON e.id = i.evento_id
            JOIN usuarios org ON org.id = e.organizador_id
            WHERE i.id = ?
            """;

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, idInscricao);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearInscricao(conex, rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar inscrição por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Inscricao inscricao) {
        String sql = "UPDATE inscricoes SET status = ? WHERE id = ?";

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, inscricao.getSituacao().name());
            stmt.setString(2, inscricao.getId());
            stmt.executeUpdate();

            salvarAtividadesDaAgenda(conex, inscricao);

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar inscrição no banco de dados: " + e.getMessage(), e);
        }
    }

    @Override
    public List<String> buscarParticipantesPorAtividade(String atividadeId) {
        String sql = """
            SELECT i.usuario_id
            FROM inscricao_atividades ia
            JOIN inscricoes i ON i.id = ia.inscricao_id
            WHERE ia.atividade_id = ? AND i.status = 'CONFIRMADA'
            """;

        List<String> participantes = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, atividadeId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    participantes.add(rs.getString("usuario_id"));
                }
            }
            return participantes;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar participantes por atividade: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Inscricao> listarPorEventoId(String eventoId) {
        String sql = """
            SELECT i.id AS insc_id, i.status AS insc_status, i.data_hora_registro AS insc_data,
                   u.id AS usu_id, u.nome AS usu_nome, u.email AS usu_email, u.senha_hash AS usu_senha, u.funcao AS usu_funcao,
                   e.id AS ev_id, e.titulo AS ev_titulo, e.descricao AS ev_desc, e.tipo AS ev_tipo,
                   e.modalidade AS ev_mod, e.endereco AS ev_end, e.data_inicio AS ev_ini, e.data_fim AS ev_fim, e.status AS ev_status,
                   org.id AS org_id, org.nome AS org_nome, org.email AS org_email, org.senha_hash AS org_senha, org.funcao AS org_funcao
            FROM inscricoes i
            JOIN usuarios u ON u.id = i.usuario_id
            JOIN eventos e ON e.id = i.evento_id
            JOIN usuarios org ON org.id = e.organizador_id
            WHERE i.evento_id = ?
            ORDER BY i.data_hora_registro ASC
            """;

        List<Inscricao> lista = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, eventoId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInscricao(conex, rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar inscrições por evento: " + e.getMessage(), e);
        }
    }

    private void salvarAtividadesDaAgenda(Connection conex, Inscricao inscricao) throws SQLException {
        if (inscricao.getAtividadesSelecionadas() == null || inscricao.getAtividadesSelecionadas().isEmpty()) {
            return;
        }

        String sql = "INSERT INTO inscricao_atividades (inscricao_id, atividade_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            for (Atividade ativ : inscricao.getAtividadesSelecionadas()) {
                stmt.setString(1, inscricao.getId());
                stmt.setString(2, ativ.getId());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private Inscricao mapearInscricao(Connection conex, ResultSet rs) throws SQLException {
        ZoneId zone = ZoneId.systemDefault();

        Usuario participante = Usuario.registrarNovo(
                rs.getString("usu_id"),
                rs.getString("usu_nome"),
                rs.getString("usu_email"),
                rs.getString("usu_senha")
        );
        if (rs.getString("usu_funcao") != null) {
            participante.atribuiFuncao(FuncaoUsuario.valueOf(rs.getString("usu_funcao")));
        }

        Usuario organizador = Usuario.registrarNovo(
                rs.getString("org_id"),
                rs.getString("org_nome"),
                rs.getString("org_email"),
                rs.getString("org_senha")
        );
        if (rs.getString("org_funcao") != null) {
            organizador.atribuiFuncao(FuncaoUsuario.valueOf(rs.getString("org_funcao")));
        }

        Evento evento = Evento.criarNovo(
                rs.getString("ev_id"),
                organizador,
                rs.getString("ev_titulo"),
                rs.getString("ev_desc"),
                TipoEvento.valueOf(rs.getString("ev_tipo")),
                ModalidadeEvento.valueOf(rs.getString("ev_mod")),
                rs.getString("ev_end"),
                rs.getTimestamp("ev_ini").toInstant().atZone(zone),
                rs.getTimestamp("ev_fim").toInstant().atZone(zone)
        );

        String inscricaoId = rs.getString("insc_id");
        List<Atividade> atividades = buscarAtividadesDaInscricao(conex, inscricaoId);

        return Inscricao.reconstituir(
                inscricaoId,
                participante,
                evento,
                rs.getTimestamp("insc_data").toInstant().atZone(zone),
                StatusInscricao.valueOf(rs.getString("insc_status")),
                atividades
        );
    }
    @Override
    public List<Inscricao> listarPorUsuarioId(String usuarioId) {
      String sql = """
        SELECT i.id AS insc_id, i.status AS insc_status, i.data_hora_registro,
               u.id AS u_id, u.nome AS u_nome, u.email AS u_email, u.senha_hash AS u_senha,
               e.id AS e_id, e.titulo AS e_titulo, e.descricao AS e_desc, e.tipo AS e_tipo,
               e.modalidade AS e_mod, e.endereco AS e_end, e.data_inicio AS e_ini, e.data_fim AS e_fim,
               org.id AS org_id, org.nome AS org_nome, org.email AS org_email, org.senha_hash AS org_senha
                 FROM inscricoes i
                 JOIN usuarios u ON u.id = i.usuario_id
                 JOIN eventos e ON e.id = i.evento_id
                 JOIN usuarios org ON org.id = e.organizador_id
                 WHERE i.usuario_id = ?
                 ORDER BY i.data_hora_registro DESC
                 """;

      List<Inscricao> lista = new ArrayList<>();
      java.time.ZoneId zone = java.time.ZoneId.systemDefault();

      try (Connection conex = getConnection();
          PreparedStatement stmt = conex.prepareStatement(sql)) {

        stmt.setString(1, usuarioId);
        try (ResultSet rs = stmt.executeQuery()) {
          while (rs.next()) {
            br.ueg.eventos.domain.model.Usuario participante = br.ueg.eventos.domain.model.Usuario.registrarNovo(
                rs.getString("u_id"),
                rs.getString("u_nome"),
                rs.getString("u_email"),
                rs.getString("u_senha")
                );
            br.ueg.eventos.domain.model.Usuario organizador = br.ueg.eventos.domain.model.Usuario.registrarNovo(
                rs.getString("org_id"),
                rs.getString("org_nome"),
                rs.getString("org_email"),
                rs.getString("org_senha")
                );
            br.ueg.eventos.domain.model.Evento evento = br.ueg.eventos.domain.model.Evento.criarNovo(
                rs.getString("e_id"),
                organizador,
                rs.getString("e_titulo"),
                rs.getString("e_desc"),
                br.ueg.eventos.domain.model.TipoEvento.valueOf(rs.getString("e_tipo")),
                br.ueg.eventos.domain.model.ModalidadeEvento.valueOf(rs.getString("e_mod")),
                rs.getString("e_end"),
                rs.getTimestamp("e_ini").toInstant().atZone(zone),
                rs.getTimestamp("e_fim").toInstant().atZone(zone)
                );
            Inscricao insc = Inscricao.reconstituir(
                rs.getString("insc_id"),
                participante,
                evento,
                rs.getTimestamp("data_hora_registro").toInstant().atZone(zone),
                br.ueg.eventos.domain.model.StatusInscricao.valueOf(rs.getString("insc_status")),
                List.of()
                );
            lista.add(insc);
          }
        }
        return lista;
      } catch (SQLException e) {
        throw new RuntimeException("Erro ao listar inscrições do usuário: " + e.getMessage(), e);
      }
    }

    private List<Atividade> buscarAtividadesDaInscricao(Connection conex, String inscricaoId) throws SQLException {
        String sql = """
            SELECT a.id, a.titulo, a.descricao, a.tipo, a.data_inicio, a.data_fim,
                   a.local_id, a.local_nome, a.local_capacidade
            FROM inscricao_atividades ia
            JOIN atividades a ON a.id = ia.atividade_id
            WHERE ia.inscricao_id = ?
            """;

        List<Atividade> atividades = new ArrayList<>();
        ZoneId zone = ZoneId.systemDefault();
        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            stmt.setString(1, inscricaoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer capacidade = rs.getObject("local_capacidade") != null
                            ? rs.getInt("local_capacidade")
                            : null;
                    Local local = new Local(
                            rs.getString("local_id"),
                            rs.getString("local_nome"),
                            capacidade
                    );
                    Atividade atividade = Atividade.criarNova(
                            rs.getString("id"),
                            rs.getString("titulo"),
                            rs.getString("descricao"),
                            TipoAtividade.valueOf(rs.getString("tipo")),
                            rs.getTimestamp("data_inicio").toInstant().atZone(zone),
                            rs.getTimestamp("data_fim").toInstant().atZone(zone),
                            local
                    );
                    atividades.add(atividade);
                }
            }
        }
        return atividades;
    }
}
