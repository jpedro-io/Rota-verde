package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Cambio;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;
import br.edu.ifba.rotaverse.model.StatusVeiculo;
import br.edu.ifba.rotaverse.model.Veiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO de veículos e categorias */
public class VeiculoDAO {

    public List<Veiculo> listar(long locadoraId) {
        String sql = "SELECT v.*, c.nome AS categoria_nome FROM veiculo v "
                   + "JOIN categoria_veiculo c ON c.id = v.categoria_id "
                   + "WHERE v.locadora_id = ? ORDER BY v.valor_diaria, v.placa";
        List<Veiculo> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar veículos: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<CategoriaVeiculo> listarCategorias(long locadoraId) {
        String sql = "SELECT id, locadora_id, nome, tarifa_base FROM categoria_veiculo "
                   + "WHERE locadora_id = ? ORDER BY tarifa_base";
        List<CategoriaVeiculo> lista = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CategoriaVeiculo cat = new CategoriaVeiculo();
                    cat.setId(rs.getLong("id"));
                    cat.setLocadoraId(rs.getLong("locadora_id"));
                    cat.setNome(rs.getString("nome"));
                    cat.setTarifaBase(rs.getDouble("tarifa_base"));
                    lista.add(cat);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar categorias: " + e.getMessage(), e);
        }
        return lista;
    }

    public Veiculo inserir(Veiculo v) {
        String sql = "INSERT INTO veiculo (locadora_id, categoria_id, placa, modelo, ano, valor_diaria, "
                   + "status, precisa_manutencao, cambio, lugares, quilometragem, imagem) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, v.getLocadoraId());
            ps.setLong(2, v.getCategoriaId());
            ps.setString(3, v.getPlaca());
            ps.setString(4, v.getModelo());
            ps.setInt(5, v.getAno());
            ps.setDouble(6, v.getValorDiaria());
            ps.setString(7, v.getStatus().name());
            ps.setBoolean(8, v.isPrecisaManutencao());
            ps.setString(9, v.getCambio().name());
            ps.setInt(10, v.getLugares());
            ps.setInt(11, v.getQuilometragem());
            ps.setString(12, v.getImagem());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) v.setId(chaves.getLong(1));
            }
            return v;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao cadastrar veículo: " + e.getMessage(), e);
        }
    }

    public CategoriaVeiculo inserirCategoria(CategoriaVeiculo cat) {
        String sql = "INSERT INTO categoria_veiculo (locadora_id, nome, tarifa_base) VALUES (?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cat.getLocadoraId());
            ps.setString(2, cat.getNome());
            ps.setDouble(3, cat.getTarifaBase());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) cat.setId(chaves.getLong(1));
            }
            return cat;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao cadastrar categoria: " + e.getMessage(), e);
        }
    }

    public void atualizarStatus(long veiculoId, StatusVeiculo status, boolean precisaManutencao) {
        String sql = "UPDATE veiculo SET status = ?, precisa_manutencao = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setBoolean(2, precisaManutencao);
            ps.setLong(3, veiculoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao atualizar veículo: " + e.getMessage(), e);
        }
    }

    public void atualizarQuilometragem(long veiculoId, int km) {
        String sql = "UPDATE veiculo SET quilometragem = ? WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, km);
            ps.setLong(2, veiculoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao atualizar quilometragem: " + e.getMessage(), e);
        }
    }

    private Veiculo mapear(ResultSet rs) throws SQLException {
        Veiculo v = new Veiculo();
        v.setId(rs.getLong("id"));
        v.setLocadoraId(rs.getLong("locadora_id"));
        v.setCategoriaId(rs.getLong("categoria_id"));
        v.setCategoriaNome(rs.getString("categoria_nome"));
        v.setPlaca(rs.getString("placa"));
        v.setModelo(rs.getString("modelo"));
        v.setAno(rs.getInt("ano"));
        v.setValorDiaria(rs.getDouble("valor_diaria"));
        v.setStatus(StatusVeiculo.valueOf(rs.getString("status")));
        v.setPrecisaManutencao(rs.getBoolean("precisa_manutencao"));
        v.setCambio(Cambio.valueOf(rs.getString("cambio")));
        v.setLugares(rs.getInt("lugares"));
        v.setQuilometragem(rs.getInt("quilometragem"));
        v.setImagem(rs.getString("imagem"));
        return v;
    }
}
