package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Cliente;
import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** DAO de usuários usando armazenamento local JSON */
public class LocalUsuarioDAO {

    public Usuario autenticar(Perfil perfil, String login, String senha) {
        List<Usuario> usuarios = LocalStorage.listarTodos(Usuario.class);
        for (Usuario u : usuarios) {
            if (u.getPerfil() == perfil && u.getSenha() != null && u.getSenha().equals(senha)) {
                if ((u.getEmail() != null && u.getEmail().equalsIgnoreCase(login)) ||
                    (u.getDocumento() != null && u.getDocumento().equals(login))) {
                    return u;
                }
            }
        }
        return null;
    }

    public List<Cliente> listarClientes(long locadoraId) {
        List<Usuario> usuarios = LocalStorage.buscarTodos(Usuario.class, u ->
            u.getLocadoraId() != null && u.getLocadoraId().equals(locadoraId) &&
            u.getPerfil() == Perfil.CLIENTE
        );
        List<Cliente> clientes = new ArrayList<>();
        for (Usuario u : usuarios) {
            Cliente c = new Cliente();
            c.setId(u.getId());
            c.setLocadoraId(u.getLocadoraId());
            c.setNome(u.getNome());
            c.setDocumento(u.getDocumento());
            c.setTelefone(u.getTelefone());
            c.setEmail(u.getEmail());
            if (u.getCriadoEm() != null) {
                c.setClienteDesde(u.getCriadoEm().toLocalDate());
            }
            clientes.add(c);
        }
        return clientes;
    }

    public List<Usuario> listarAtendentes(long locadoraId) {
        return LocalStorage.buscarTodos(Usuario.class, u ->
            u.getLocadoraId() != null && u.getLocadoraId().equals(locadoraId) &&
            u.getPerfil() == Perfil.ATENDENTE
        );
    }

    public List<Usuario> listarGestao(long locadoraId) {
        return LocalStorage.buscarTodos(Usuario.class, u ->
            u.getLocadoraId() != null && u.getLocadoraId().equals(locadoraId) &&
            u.getPerfil() == Perfil.GESTAO
        );
    }

    public Cliente cadastrarCliente(String nome, String documento, String telefone, String email) {
        Cliente novo = new Cliente(nome, documento, telefone, email);
        novo.setLocadoraId(1L);
        Usuario u = new Usuario();
        u.setLocadoraId(1L);
        u.setNome(nome);
        u.setDocumento(documento);
        u.setTelefone(telefone);
        u.setEmail(email);
        u.setPerfil(Perfil.CLIENTE);
        u.setSenha("123456");
        LocalStorage.adicionar(u);
        novo.setId(u.getId());
        return novo;
    }

    public Usuario cadastrarUsuario(Usuario usuario, String senha) {
        usuario.setSenha(senha);
        return LocalStorage.adicionar(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return LocalStorage.buscarPorId(Usuario.class, id);
    }

    public Usuario buscarPorDocumento(String documento) {
        return LocalStorage.buscarPrimeiro(Usuario.class, u ->
            u.getDocumento() != null && u.getDocumento().equals(documento)
        );
    }

    public Usuario buscarPorEmail(String email) {
        return LocalStorage.buscarPrimeiro(Usuario.class, u ->
            u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)
        );
    }

    public boolean existeDocumento(String documento) {
        return LocalStorage.buscarPrimeiro(Usuario.class, u ->
            u.getDocumento() != null && u.getDocumento().equals(documento)
        ) != null;
    }

    public boolean existeEmail(String email) {
        return LocalStorage.buscarPrimeiro(Usuario.class, u ->
            u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)
        ) != null;
    }

    public void atualizar(Usuario usuario) {
        LocalStorage.atualizar(usuario);
    }

    public void remover(Long id) {
        LocalStorage.remover(Usuario.class, id);
    }

    public List<Usuario> listarTodos() {
        return LocalStorage.listarTodos(Usuario.class);
    }
}