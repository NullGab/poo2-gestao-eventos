package br.ueg.eventos.infrastructure.adapter.out.postgres;

import br.ueg.eventos.application.port.out.EventoRepositoryPort;
import br.ueg.eventos.domain.model.Atividade;
import br.ueg.eventos.domain.model.Evento;
import br.ueg.eventos.domain.model.FuncaoUsuario;
import br.ueg.eventos.domain.model.Local;
import br.ueg.eventos.domain.model.ModalidadeEvento;
import br.ueg.eventos.domain.model.StatusEvento;
import br.ueg.eventos.domain.model.TipoAtividade;
import br.ueg.eventos.domain.model.TipoEvento;
import br.ueg.eventos.domain.model.Usuario;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventoRepositoryPostgres implements EventoRepositoryPort {

    private final String url;
    private final String user;
    private final String password;

    public EventoRepositoryPostgres(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Evento salvar(Evento evento) {
        String sql = """
            INSERT INTO eventos (id, organizador_id, titulo, descricao, tipo, modalidade, endereco, data_inicio, data_fim, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                titulo = EXCLUDED.titulo,
                descricao = EXCLUDED.descricao,
                tipo = EXCLUDED.tipo,
                modalidade = EXCLUDED.modalidade,
                endereco = EXCLUDED.endereco,
                data_inicio = EXCLUDED.data_inicio,
                data_fim = EXCLUDED.data_fim,
                status = EXCLUDED.status
            """;

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, evento.getId());
            stmt.setString(2, evento.getOrganizador().getId());
            stmt.setString(3, evento.getTitulo());
            stmt.setString(4, evento.getDescricao());
            stmt.setString(5, evento.getTipo().name());
            stmt.setString(6, evento.getModalidade().name());
            stmt.setString(7, evento.getEndereco());
            stmt.setTimestamp(8, Timestamp.from(evento.getDataInicio().toInstant()));
            stmt.setTimestamp(9, Timestamp.from(evento.getDataFim().toInstant()));
            stmt.setString(10, evento.getSituacao().name());

            stmt.executeUpdate();

            salvarLocaisDoEvento(conex, evento);
            salvarAtividadesDoEvento(conex, evento);

            return evento;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar evento no banco de dados: " + e.getMessage(), e);
        }
    }

    private void salvarLocaisDoEvento(Connection conex, Evento evento) throws SQLException {
        if (evento.getLocaisDisponiveis() == null || evento.getLocaisDisponiveis().isEmpty()) {
            return;
        }
        String sql = """
            INSERT INTO evento_locais (id, evento_id, nome, capacidade)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                nome = EXCLUDED.nome,
                capacidade = EXCLUDED.capacidade
            """;

        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            for (Local l : evento.getLocaisDisponiveis()) {
                stmt.setString(1, l.getId());
                stmt.setString(2, evento.getId());
                stmt.setString(3, l.getNome());
                if (l.getCapacidade() != null) {
                    stmt.setInt(4, l.getCapacidade());
                } else {
                    stmt.setNull(4, Types.INTEGER);
                }
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
    public void excluirLocalDoEvento(String eventoId, String localId) {
      String sqlVerificaUso = "SELECT 1 FROM atividades WHERE evento_id = ? AND local_id = ? LIMIT 1";
      String sqlDelete = "DELETE FROM evento_locais WHERE evento_id = ? AND id = ?";

      try (Connection conex = getConnection()) {
        try (PreparedStatement check = conex.prepareStatement(sqlVerificaUso)) {
          check.setString(1, eventoId);
          check.setString(2, localId);
          try (ResultSet rs = check.executeQuery()) {
            if (rs.next()) {
              throw new br.ueg.eventos.domain.exception.DomainRuleException(
                  "Não é possível excluir este local pois já existem atividades alocadas nele.");
            }
          }
        }
        try (PreparedStatement stmt = conex.prepareStatement(sqlDelete)) {
          stmt.setString(1, eventoId);
          stmt.setString(2, localId);
          stmt.executeUpdate();
        }
      } catch (SQLException e) {
        throw new RuntimeException("Erro ao excluir local do evento: " + e.getMessage(), e);
      }
    }

    private void salvarAtividadesDoEvento(Connection conex, Evento evento) throws SQLException {
        if (evento.getAtividades() == null || evento.getAtividades().isEmpty()) {
            return;
        }
        String sql = """
            INSERT INTO atividades (id, evento_id, titulo, descricao, tipo, data_inicio, data_fim, local_id, local_nome, local_capacidade)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                titulo = EXCLUDED.titulo,
                descricao = EXCLUDED.descricao,
                tipo = EXCLUDED.tipo,
                data_inicio = EXCLUDED.data_inicio,
                data_fim = EXCLUDED.data_fim,
                local_id = EXCLUDED.local_id,
                local_nome = EXCLUDED.local_nome,
                local_capacidade = EXCLUDED.local_capacidade
            """;

        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            for (Atividade a : evento.getAtividades()) {
                stmt.setString(1, a.getId());
                stmt.setString(2, evento.getId());
                stmt.setString(3, a.getTitulo());
                stmt.setString(4, a.getDescricao());
                stmt.setString(5, a.getTipo().name());
                stmt.setTimestamp(6, Timestamp.from(a.getDataInicio().toInstant()));
                stmt.setTimestamp(7, Timestamp.from(a.getDataFim().toInstant()));
                stmt.setString(8, a.getLocal().getId());
                stmt.setString(9, a.getLocal().getNome());
                if (a.getLocal().getCapacidade() != null) {
                    stmt.setInt(10, a.getLocal().getCapacidade());
                } else {
                    stmt.setNull(10, Types.INTEGER);
                }
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public Optional<Evento> buscarPorId(String id) {
        String sql = """
            SELECT e.*, u.id AS org_id, u.nome AS org_nome, u.email AS org_email, u.senha_hash AS org_senha, u.funcao AS org_funcao
            FROM eventos e
            JOIN usuarios u ON u.id = e.organizador_id
            WHERE e.id = ?
            """;

        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearEvento(conex, rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar evento por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Evento> buscarTodos() {
        String sql = """
            SELECT e.*, u.id AS org_id, u.nome AS org_nome, u.email AS org_email, u.senha_hash AS org_senha, u.funcao AS org_funcao
            FROM eventos e
            JOIN usuarios u ON u.id = e.organizador_id
            ORDER BY e.data_inicio ASC
            """;

        List<Evento> lista = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEvento(conex, rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar todos os eventos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Evento> buscarPorOrganizadorId(String organizadorId) {
        String sql = """
            SELECT e.*, u.id AS org_id, u.nome AS org_nome, u.email AS org_email, u.senha_hash AS org_senha, u.funcao AS org_funcao
            FROM eventos e
            JOIN usuarios u ON u.id = e.organizador_id
            WHERE e.organizador_id = ?
            ORDER BY e.data_inicio ASC
            """;

        List<Evento> lista = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, organizadorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEvento(conex, rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar eventos por organizador: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Evento> buscarPorStatus(StatusEvento status) {
        String sql = """
            SELECT e.*, u.id AS org_id, u.nome AS org_nome, u.email AS org_email, u.senha_hash AS org_senha, u.funcao AS org_funcao
            FROM eventos e
            JOIN usuarios u ON u.id = e.organizador_id
            WHERE e.status = ?
            ORDER BY e.data_inicio ASC
            """;

        List<Evento> lista = new ArrayList<>();
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, status.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearEvento(conex, rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar eventos por status: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletarPorId(String id) {
        String sql = "DELETE FROM eventos WHERE id = ?";
        try (Connection conex = getConnection();
             PreparedStatement stmt = conex.prepareStatement(sql)) {

            stmt.setString(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao deletar evento: " + e.getMessage(), e);
        }
    }

    private Evento mapearEvento(Connection conex, ResultSet rs) throws SQLException {
        ZoneId zone = ZoneId.systemDefault();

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
                rs.getString("id"),
                organizador,
                rs.getString("titulo"),
                rs.getString("descricao"),
                TipoEvento.valueOf(rs.getString("tipo")),
                ModalidadeEvento.valueOf(rs.getString("modalidade")),
                rs.getString("endereco"),
                rs.getTimestamp("data_inicio").toInstant().atZone(zone),
                rs.getTimestamp("data_fim").toInstant().atZone(zone)
        );

        carregarLocaisDoEvento(conex, evento);
        carregarAtividadesDoEvento(conex, evento);

        StatusEvento statusBanco = StatusEvento.valueOf(rs.getString("status"));
        if (statusBanco == StatusEvento.PUBLICADO) {
            evento.publicar();
        } else if (statusBanco == StatusEvento.ENCERRADO) {
            evento.encerrar();
        } else if (statusBanco == StatusEvento.CANCELADO) {
            evento.cancelar();
        }

        return evento;
    }

    private void carregarLocaisDoEvento(Connection conex, Evento evento) throws SQLException {
        String sql = "SELECT id, nome, capacidade FROM evento_locais WHERE evento_id = ?";
        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            stmt.setString(1, evento.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer cap = rs.getObject("capacidade") != null ? rs.getInt("capacidade") : null;
                    Local local = new Local(rs.getString("id"), rs.getString("nome"), cap);
                    boolean jaExiste = evento.getLocaisDisponiveis().stream()
                            .anyMatch(l -> l.getNome().equalsIgnoreCase(local.getNome()) || l.getId().equals(local.getId()));
                    if (!jaExiste) {
                        evento.cadastrarLocal(local);
                    }
                }
            }
        }
    }

    private void carregarAtividadesDoEvento(Connection conex, Evento evento) throws SQLException {
        String sql = "SELECT * FROM atividades WHERE evento_id = ? ORDER BY data_inicio ASC";
        ZoneId zone = ZoneId.systemDefault();

        try (PreparedStatement stmt = conex.prepareStatement(sql)) {
            stmt.setString(1, evento.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Integer cap = rs.getObject("local_capacidade") != null ? rs.getInt("local_capacidade") : null;
                    Local local = new Local(
                            rs.getString("local_id"),
                            rs.getString("local_nome"),
                            cap
                    );

                    boolean jaCadastrado = evento.getLocaisDisponiveis().stream()
                            .anyMatch(l -> l.getNome().equalsIgnoreCase(local.getNome()) || l.getId().equals(local.getId()));
                    if (!jaCadastrado) {
                        evento.cadastrarLocal(local);
                    }

                    Atividade ativ = Atividade.criarNova(
                            rs.getString("id"),
                            rs.getString("titulo"),
                            rs.getString("descricao"),
                            TipoAtividade.valueOf(rs.getString("tipo")),
                            rs.getTimestamp("data_inicio").toInstant().atZone(zone),
                            rs.getTimestamp("data_fim").toInstant().atZone(zone),
                            local
                    );
                    evento.adicionarAtividade(ativ);
                }
            }
        }
    }
}
