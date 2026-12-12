package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Cliente;
import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO de usuários */
public class UsuarioDAO {

    public Usuario autenticar(Perfil perfil, String login, String senha) {
        String sql = "SELECT id, locadora_id, nome, documento, email, perfil "
                   + "FROM usuario WHERE perfil = ? AND senha = ? "
                   + "AND (LOWER(email) = LOWER(?) OR documento = ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, perfil.name());
            ps.setString(2, senha);
            ps.setString(3, login);
            ps.setString(4, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao autenticar: " + e.getMessage(), e);
        }
    }

    public List<Cliente> listarClientes(long locadoraId) {
        String sql = "SELECT id, locadora_id, nome, documento, email, criado_em "
                   + "FROM usuario WHERE perfil = 'CLIENTE' AND locadora_id = ? ORDER BY nome";
        List<Cliente> clientes = new ArrayList<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, locadoraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cliente cli = new Cliente();
                    cli.setId(rs.getLong("id"));
                    cli.setLocadoraId(rs.getLong("locadora_id"));
                    cli.setNome(rs.getString("nome"));
                    cli.setDocumento(rs.getString("documento"));
                    cli.setEmail(rs.getString("email"));
                    java.sql.Date desde = rs.getDate("criado_em");
                    if (desde != null) cli.setClienteDesde(desde.toLocalDate());
                    clientes.add(cli);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao listar clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    public Cliente cadastrar(Cliente cli, String senha) {
        String sql = "INSERT INTO usuario (locadora_id, nome, documento, telefone, email, senha, perfil, criado_em) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 'CLIENTE', CURRENT_DATE)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cli.getLocadoraId());
            ps.setString(2, cli.getNome());
            ps.setString(3, cli.getDocumento());
            ps.setString(4, cli.getTelefone());
            ps.setString(5, cli.getEmail());
            ps.setString(6, senha);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) cli.setId(chaves.getLong(1));
            }
            return cli;
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao cadastrar cliente: " + e.getMessage(), e);
        }
    }

    public void cadastrarUsuario(Usuario cli, String senha) {
        String sql = "INSERT INTO usuario (locadora_id, nome, documento, email, senha, perfil, criado_em) "
                   + "VALUES (?, ?, ?, ?, ?, ?, CURRENT_DATE)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, cli.getLocadoraId());
            ps.setString(2, cli.getNome());
            ps.setString(3, cli.getDocumento());
            ps.setString(4, cli.getEmail());
            ps.setString(5, senha);
            ps.setString(6, cli.getPerfil().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) cli.setId(chaves.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao cadastrar usuário: " + e.getMessage(), e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setLocadoraId(rs.getLong("locadora_id"));
        u.setNome(rs.getString("nome"));
        u.setDocumento(rs.getString("documento"));
        u.setEmail(rs.getString("email"));
        u.setPerfil(Perfil.valueOf(rs.getString("perfil")));
        return u;
    }
}
