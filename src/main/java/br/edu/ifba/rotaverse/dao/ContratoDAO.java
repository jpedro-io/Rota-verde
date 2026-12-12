package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.RankingItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DAO de contratos e relatórios */
public class ContratoDAO {

    private static final String SELECT_BASE =
            "SELECT ct.id, ct.reserva_id, ct.cliente_id, ct.veiculo_id, ct.momento_retirada, "
          + "       ct.momento_devolucao, ct.tarifa_diaria, ct.valor_total, ct.quilometragem_devolucao, "
          + "       ct.combustivel_devolucao, ct.avaria, ct.franquia_avaria, ct.checklist_saida, ct.observacao, "
          + "       u.nome AS cliente_nome, v.placa AS veiculo_placa, v.modelo AS veiculo_modelo, "
          + "       v.imagem AS veiculo_imagem "
          + "FROM contrato ct "
          + "JOIN usuario u ON u.id = ct.cliente_id "
          + "JOIN veiculo v ON v.id = ct.veiculo_id ";

    public List<Contrato> listarTodos(long locadoraId) {
        String sql = SELECT_BASE + "WHERE v.locadora_id = ? ORDER BY ct.momento_retirada DESC";
        List<Contrato> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar contratos: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Contrato> listarDoCliente(long clienteId) {
        String sql = SELECT_BASE + "WHERE ct.cliente_id = ? ORDER BY ct.momento_retirada DESC";
        List<Contrato> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar contratos do cliente: " + e.getMessage(), e);
        }
        return lista;
    }

    public Contrato inserir(Contrato ct) {
        String sql = "INSERT INTO contrato (reserva_id, cliente_id, veiculo_id, momento_retirada, tarifa_diaria, "
                   + "checklist_saida) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, ct.getReservaId());
            ps.setLong(2, ct.getClienteId());
            ps.setLong(3, ct.getVeiculoId());
            ps.setTimestamp(4, Timestamp.valueOf(ct.getMomentoRetirada()));
            ps.setDouble(5, ct.getTarifaDiaria());
            ps.setString(6, ct.getChecklistSaida());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) ct.setId(chaves.getLong(1));
            }
            return ct;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao registrar retirada: " + e.getMessage(), e);
        }
    }

    public void registrarDevolucao(Contrato ct) {
        String sql = "UPDATE contrato SET momento_devolucao = ?, valor_total = ?, quilometragem_devolucao = ?, "
                   + "combustivel_devolucao = ?, avaria = ?, franquia_avaria = ?, observacao = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(ct.getMomentoDevolucao()));
            ps.setDouble(2, ct.getValorTotal());
            ps.setInt(3, ct.getQuilometragemDevolucao() == null ? 0 : ct.getQuilometragemDevolucao());
            ps.setString(4, ct.getCombustivelDevolucao());
            ps.setBoolean(5, ct.isAvaria());
            ps.setDouble(6, ct.getFranquiaAvaria());
            ps.setString(7, ct.getObservacao());
            ps.setLong(8, ct.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao registrar devolução: " + e.getMessage(), e);
        }
    }

    // Relatórios (telas G1 e G2)

    public List<RankingItem> veiculosMaisUtilizados(long locadoraId, int limite) {
        String sql = "SELECT v.modelo, v.placa, cat.nome AS categoria, v.imagem, COUNT(ct.id) AS total "
                   + "FROM veiculo v "
                   + "JOIN categoria_veiculo cat ON cat.id = v.categoria_id "
                   + "LEFT JOIN contrato ct ON ct.veiculo_id = v.id "
                   + "WHERE v.locadora_id = ? "
                   + "GROUP BY v.id, v.modelo, v.placa, cat.nome, v.imagem "
                   + "ORDER BY total DESC, v.modelo LIMIT ?";
        List<RankingItem> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new RankingItem(rs.getString("modelo"),
                            rs.getString("placa") + " · " + rs.getString("categoria"),
                            rs.getLong("total"), "loc.", rs.getString("imagem"), null));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha no ranking de veículos: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<RankingItem> clientesComMaisLocacoes(long locadoraId, int limite) {
        String sql = "SELECT u.nome, u.criado_em, COUNT(ct.id) AS total "
                   + "FROM usuario u LEFT JOIN contrato ct ON ct.cliente_id = u.id "
                   + "WHERE u.perfil = 'CLIENTE' AND u.locadora_id = ? "
                   + "GROUP BY u.id, u.nome, u.criado_em ORDER BY total DESC, u.nome LIMIT ?";
        List<RankingItem> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String nome = rs.getString("nome");
                    java.sql.Date desde = rs.getDate("criado_em");
                    String sub = desde == null ? "cliente" : "cliente desde " + desde.toLocalDate().getYear();
                    lista.add(new RankingItem(nome, sub, rs.getLong("total"), "loc.", null, iniciais(nome)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha no ranking de clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    public Map<String, Long> locacoesPorCategoria(long locadoraId) {
        String sql = "SELECT cat.nome, COUNT(ct.id) AS total "
                   + "FROM categoria_veiculo cat "
                   + "LEFT JOIN veiculo v ON v.categoria_id = cat.id "
                   + "LEFT JOIN contrato ct ON ct.veiculo_id = v.id "
                   + "WHERE cat.locadora_id = ? GROUP BY cat.id, cat.nome ORDER BY cat.tarifa_base";
        Map<String, Long> mapa = new LinkedHashMap<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) mapa.put(rs.getString("nome"), rs.getLong("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha no gráfico por categoria: " + e.getMessage(), e);
        }
        return mapa;
    }

    public double receitaDoMes(long locadoraId) {
        String sql = "SELECT COALESCE(SUM(ct.valor_total), 0) FROM contrato ct "
                   + "JOIN veiculo v ON v.id = ct.veiculo_id "
                   + "WHERE v.locadora_id = ? AND ct.momento_devolucao IS NOT NULL "
                   + "AND EXTRACT(MONTH FROM ct.momento_devolucao) = EXTRACT(MONTH FROM CURRENT_DATE) "
                   + "AND EXTRACT(YEAR FROM ct.momento_devolucao) = EXTRACT(YEAR FROM CURRENT_DATE)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao calcular receita: " + e.getMessage(), e);
        }
    }

    private String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, 1).toUpperCase();
        return (p[0].substring(0, 1) + p[p.length - 1].substring(0, 1)).toUpperCase();
    }

    private Contrato mapear(ResultSet rs) throws SQLException {
        Contrato ct = new Contrato();
        ct.setId(rs.getLong("id"));
        ct.setReservaId(rs.getLong("reserva_id"));
        ct.setClienteId(rs.getLong("cliente_id"));
        ct.setClienteNome(rs.getString("cliente_nome"));
        ct.setVeiculoId(rs.getLong("veiculo_id"));
        ct.setVeiculoPlaca(rs.getString("veiculo_placa"));
        ct.setVeiculoModelo(rs.getString("veiculo_modelo"));
        ct.setVeiculoImagem(rs.getString("veiculo_imagem"));
        ct.setMomentoRetirada(rs.getTimestamp("momento_retirada").toLocalDateTime());
        Timestamp dev = rs.getTimestamp("momento_devolucao");
        if (dev != null) ct.setMomentoDevolucao(dev.toLocalDateTime());
        ct.setTarifaDiaria(rs.getDouble("tarifa_diaria"));
        double total = rs.getDouble("valor_total");
        if (!rs.wasNull()) ct.setValorTotal(total);
        int km = rs.getInt("quilometragem_devolucao");
        if (!rs.wasNull()) ct.setQuilometragemDevolucao(km);
        ct.setCombustivelDevolucao(rs.getString("combustivel_devolucao"));
        ct.setAvaria(rs.getBoolean("avaria"));
        ct.setFranquiaAvaria(rs.getDouble("franquia_avaria"));
        ct.setChecklistSaida(rs.getString("checklist_saida"));
        ct.setObservacao(rs.getString("observacao"));
        return ct;
    }
}
