package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Armazenamento local de usuários em arquivo de texto delimited (CSV-like).
 * Substitui o UsuarioDAO baseando em banco de dados, usando apenas Java padrão.
 */
public final class LocalUserStore {

    private static final String USUARIOS_DIR = "usuarios";
    private static final String FILE_NAME = "usuarios.txt";

    private static final Path USUARIOS_PATH = Paths.get(USUARIOS_DIR, FILE_NAME);

    private LocalUserStore() { }

    /**
     * Formato: documento|nome|email|telefone|perfil
     * Um usuário por linha.
     */
    private static String formatarLinha(Usuario u) {
        return u.getDocumento() + "|" + u.getNome() + "|" + u.getEmail() + "|"
                + (u.getTelefone() != null ? u.getTelefone() : "") + "|" + u.getPerfil();
    }

    /**
     * Parse uma linha do arquivo para Usuario.
     */
    private static Usuario parseLinha(String linha) {
        String[] parts = linha.split("\\|");
        if (parts.length < 5) return null;
        Usuario u = new Usuario();
        u.setDocumento(parts[0]);
        u.setNome(parts[1]);
        u.setEmail(parts[2]);
        u.setTelefone(parts[3].isEmpty() ? null : parts[3]);
        u.setPerfil(Perfil.valueOf(parts[4]));
        return u;
    }

    /**
     * Salva a lista de usuários no arquivo texto local.
     */
    public static void salvarUsuarios(List<Usuario> usuarios) {
        try {
            Files.createDirectories(Paths.get(USUARIOS_DIR));
            List<String> linhas = new ArrayList<>();
            for (Usuario u : usuarios) {
                linhas.add(formatarLinha(u));
            }
            Files.write(USUARIOS_PATH, linhas, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("[localstore] Usuários salvos em: " + USUARIOS_PATH.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[localstore] Erro ao salvar usuários: " + e.getMessage());
        }
    }

    /**
     * Carrega a lista de usuários do arquivo texto local.
     * Se o arquivo não existir, retorna lista vazia.
     */
    public static List<Usuario> carregarUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();
        if (!Files.exists(USUARIOS_PATH)) {
            System.out.println("[localstore] Nenhum arquivo de usuários encontrado. Criando novo armazenamento.");
            return usuarios;
        }
        try {
            List<String> linhas = Files.readAllLines(USUARIOS_PATH);
            for (String linha : linhas) {
                Usuario u = parseLinha(linha.trim());
                if (u != null) {
                    usuarios.add(u);
                }
            }
            System.out.println("[localstore] " + usuarios.size() + " usuários carregados de: " + USUARIOS_PATH.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[localstore] Erro ao carregar usuários: " + e.getMessage());
        }
        return usuarios;
    }

    /**
     * Adiciona um novo usuário ao armazenamento local.
     * Retorna false se já existir usuário com mesmo documento ou email.
     */
    public static boolean adicionarUsuario(Usuario usuario) {
        List<Usuario> usuarios = carregarUsuarios();

        // Verificar se já existe usuário com mesmo documento ou email
        for (Usuario u : usuarios) {
            if (u.getDocumento() != null && u.getDocumento().equals(usuario.getDocumento())) {
                System.err.println("[localstore] Já existe usuário com documento: " + usuario.getDocumento());
                return false;
            }
            if (u.getEmail() != null && u.getEmail().equals(usuario.getEmail())) {
                System.err.println("[localstore] Já existe usuário com email: " + usuario.getEmail());
                return false;
            }
        }

        usuarios.add(usuario);
        salvarUsuarios(usuarios);
        System.out.println("[localstore] Usuário adicionado: " + usuario.getNome() + " (perfil: " + usuario.getPerfil() + ")");
        return true;
    }

    /**
     * Remover usuário por documento.
     */
    public static boolean removerUsuario(String documento) {
        List<Usuario> usuarios = carregarUsuarios();
        boolean removed = usuarios.removeIf(u -> u.getDocumento() != null && u.getDocumento().equals(documento));
        if (removed) {
            salvarUsuarios(usuarios);
            System.out.println("[localstore] Usuário removido: " + documento);
        }
        return removed;
    }

    /**
     * Buscar usuário por documento.
     */
    public static Usuario buscarPorDocumento(String documento) {
        List<Usuario> usuarios = carregarUsuarios();
        for (Usuario u : usuarios) {
            if (u.getDocumento() != null && u.getDocumento().equals(documento)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Listar todos os usuários.
     */
    public static List<Usuario> listarTodos() {
        return carregarUsuarios();
    }

    /**
     * Contar total de usuários.
     */
    public static int contador() {
        return carregarUsuarios().size();
    }
}