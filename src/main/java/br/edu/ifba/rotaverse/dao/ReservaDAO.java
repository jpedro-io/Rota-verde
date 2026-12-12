package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** DAO de reservas e fila de espera */
public class ReservaDAO {

    private static final String SELECT_BASE =
            "SELECT r.id, r.locadora_id, r.cliente_id, r.veiculo_id, r.categoria_id, r.inicio, r.fim, "
          + "       r.status, r.ordem_solicitacao, u.nome AS cliente_nome, "
          + "       v.placa AS veiculo_placa, v.modelo AS veiculo_modelo, v.imagem AS veiculo_imagem, "
          + "       c.nome AS categoria_nome "
          + "FROM reserva r "
          + "JOIN usuario u ON u.id = r.cliente_id "
          + "JOIN categoria_veiculo c ON c.id = r.categoria_id "
          + "LEFT JOIN veiculo v ON v.id = r.veiculo_id ";

    public List<Reserva> listarAtivas(long locadoraId) {
        String sql = SELECT_BASE + "WHERE r.locadora_id = ? AND r.status IN ('CONFIRMADA','ESPERA') "
                   + "ORDER BY r.inicio";
        return consultar(sql, locadoraId);
    }

    public List<Reserva> listarDoCliente(long clienteId) {
        String sql = SELECT_BASE + "WHERE r.cliente_id = ? ORDER BY r.inicio DESC";
        return consultar(sql, clienteId);
    }

    public List<Reserva> listarFila(long categoriaId) {
        String sql = SELECT_BASE
                   + "JOIN fila_espera f ON f.reserva_id = r.id "
                   + "WHERE f.categoria_id = ? ORDER BY f.ordem";
        return consultar(sql, categoriaId);
    }

    public List<Reserva> listarFilas(long locadoraId) {
        String sql = SELECT_BASE
                   + "JOIN fila_espera f ON f.reserva_id = r.id "
                   + "WHERE r.locadora_id = ? ORDER BY f.categoria_id, f.ordem";
        return consultar(sql, locadoraId);
    }

    private List<Reserva> consultar(String sql, long parametro) {
        List<Reserva> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao consultar reservas: " + e.getMessage(), e);
        }
        return lista;
    }

    public Reserva inserir(Reserva r) {
        String sql = "INSERT INTO reserva (locadora_id, cliente_id, veiculo_id, categoria_id, inicio, fim, "
                   + "status, ordem_solicitacao) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getLocadoraId());
            ps.setLong(2, r.getClienteId());
            if (r.getVeiculoId() == null) ps.setNull(3, java.sql.Types.BIGINT);
            else ps.setLong(3, r.getVeiculoId());
            ps.setLong(4, r.getCategoriaId());
            ps.setTimestamp(5, Timestamp.valueOf(r.getInicio()));
            ps.setTimestamp(6, Timestamp.valueOf(r.getFim()));
            ps.setString(7, r.getStatus().name());
            ps.setTimestamp(8, Timestamp.valueOf(r.getOrdemSolicitacao()));
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) r.setId(chaves.getLong(1));
            }
            return r;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao registrar reserva: " + e.getMessage(), e);
        }
    }

    public void atualizarStatus(long reservaId, StatusReserva status) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE reserva SET status = ? WHERE id = ?")) {
            ps.setString(1, status.name());
            ps.setLong(2, reservaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao atualizar reserva: " + e.getMessage(), e);
        }
    }

    public void atualizarVeiculo(long reservaId, long veiculoId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE reserva SET veiculo_id = ? WHERE id = ?")) {
            ps.setLong(1, veiculoId);
            ps.setLong(2, reservaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao associar veículo à reserva: " + e.getMessage(), e);
        }
    }

    public void entrarNaFila(long categoriaId, long reservaId) {
        String proxima = "SELECT COALESCE(MAX(ordem), 0) + 1 FROM fila_espera WHERE categoria_id = ?";
        try (Connection c = Database.getConnection()) {
            int ordem = 1;
            try (PreparedStatement ps = c.prepareStatement(proxima)) {
                ps.setLong(1, categoriaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) ordem = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO fila_espera (categoria_id, reserva_id, ordem) VALUES (?, ?, ?)")) {
                ps.setLong(1, categoriaId);
                ps.setLong(2, reservaId);
                ps.setInt(3, ordem);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao entrar na fila: " + e.getMessage(), e);
        }
    }

    public void sairDaFila(long reservaId) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM fila_espera WHERE reserva_id = ?")) {
            ps.setLong(1, reservaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao sair da fila: " + e.getMessage(), e);
        }
    }

    public void reordenarFila(long categoriaId) {
        List<Long> ids = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT reserva_id FROM fila_espera WHERE categoria_id = ? ORDER BY ordem")) {
            ps.setLong(1, categoriaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ids.add(rs.getLong(1));
            }
            int ordem = 1;
            try (PreparedStatement up = c.prepareStatement(
                    "UPDATE fila_espera SET ordem = ? WHERE reserva_id = ?")) {
                for (Long id : ids) {
                    up.setInt(1, ordem++);
                    up.setLong(2, id);
                    up.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao reordenar a fila: " + e.getMessage(), e);
        }
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getLong("id"));
        r.setLocadoraId(rs.getLong("locadora_id"));
        r.setClienteId(rs.getLong("cliente_id"));
        r.setClienteNome(rs.getString("cliente_nome"));
        long veiculoId = rs.getLong("veiculo_id");
        r.setVeiculoId(rs.wasNull() ? null : veiculoId);
        r.setCategoriaId(rs.getLong("categoria_id"));
        r.setCategoriaNome(rs.getString("categoria_nome"));
        r.setInicio(rs.getTimestamp("inicio").toLocalDateTime());
        r.setFim(rs.getTimestamp("fim").toLocalDateTime());
        r.setStatus(StatusReserva.valueOf(rs.getString("status")));
        r.setOrdemSolicitacao(rs.getTimestamp("ordem_solicitacao").toLocalDateTime());
        r.setVeiculoPlaca(rs.getString("veiculo_placa"));
        r.setVeiculoModelo(rs.getString("veiculo_modelo"));
        r.setVeiculoImagem(rs.getString("veiculo_imagem"));
        return r;
    }
}
