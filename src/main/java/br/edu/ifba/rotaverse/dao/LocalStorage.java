package br.edu.ifba.rotaverse.dao;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/**
 * Armazenamento local baseado em arquivos JSON.
 * Substitui o banco de dados relacional por persistência em arquivos no diretório do usuário.
 */
public final class LocalStorage {

    private static final String APP_DIR_NAME = "rotaverde-data";
    private static final String DATA_DIR_NAME = "data";
    private static final ObjectMapper MAPPER = criarMapper();
    private static final Path BASE_PATH = resolverBasePath();
    private static final Path DATA_PATH = BASE_PATH.resolve(DATA_DIR_NAME);

    // Contadores de ID por tipo de entidade
    private static final java.util.Map<Class<?>, AtomicLong> ID_COUNTERS = new java.util.concurrent.ConcurrentHashMap<>();

    private LocalStorage() { }

    private static ObjectMapper criarMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
        mapper.setVisibility(PropertyAccessor.GETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.SETTER, JsonAutoDetect.Visibility.NONE);
        mapper.setVisibility(PropertyAccessor.IS_GETTER, JsonAutoDetect.Visibility.NONE);
        return mapper;
    }

    private static Path resolverBasePath() {
        // Tenta usar o diretório do JAR (produção) ou o diretório de trabalho (dev)
        try {
            String jarPath = LocalStorage.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            Path jarFile = Paths.get(jarPath);
            if (Files.isRegularFile(jarFile) && jarFile.toString().endsWith(".jar")) {
                return jarFile.getParent().resolve(APP_DIR_NAME);
            }
        } catch (Exception ignored) { }
        // Fallback: diretório de trabalho atual
        return Paths.get("").toAbsolutePath().resolve(APP_DIR_NAME);
    }

    /**
     * Inicializa o diretório de dados se não existir.
     */
    public static synchronized void inicializar() {
        try {
            Files.createDirectories(DATA_PATH);
            System.out.println("[LocalStorage] Diretório de dados: " + DATA_PATH.toAbsolutePath());
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao criar diretório de dados: " + e.getMessage(), e);
        }
    }

    /**
     * Obtém o caminho do arquivo para um tipo de entidade.
     */
    private static Path getFilePath(Class<?> entityClass) {
        String fileName = entityClass.getSimpleName().toLowerCase() + ".json";
        return DATA_PATH.resolve(fileName);
    }

    /**
     * Carrega a lista de entidades de um arquivo JSON.
     */
    public static <T> List<T> carregar(Class<T> entityClass) {
        inicializar();
        Path file = getFilePath(entityClass);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try {
            String json = Files.readString(file);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            com.fasterxml.jackson.core.type.TypeReference<List<T>> typeRef = new com.fasterxml.jackson.core.type.TypeReference<List<T>>() {};
            return MAPPER.readValue(json, MAPPER.getTypeFactory().constructCollectionType(List.class, entityClass));
        } catch (IOException e) {
            System.err.println("[LocalStorage] Erro ao carregar " + entityClass.getSimpleName() + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Salva a lista de entidades em um arquivo JSON.
     */
    public static <T> void salvar(Class<T> entityClass, List<T> entidades) {
        inicializar();
        Path file = getFilePath(entityClass);
        try {
            String json = MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(entidades);
            Files.writeString(file, json);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao salvar " + entityClass.getSimpleName() + ": " + e.getMessage(), e);
        }
    }

    /**
     * Obtém o próximo ID disponível para um tipo de entidade.
     */
    public static synchronized long proximoId(Class<?> entityClass) {
        AtomicLong counter = ID_COUNTERS.computeIfAbsent(entityClass, k -> new AtomicLong(0));
        List<?> existentes = carregar((Class<?>) entityClass);
        long maxId = existentes.stream()
                .mapToLong(e -> {
                    try {
                        return (Long) e.getClass().getMethod("getId").invoke(e);
                    } catch (Exception ex) {
                        return 0L;
                    }
                })
                .max()
                .orElse(0L);
        counter.set(maxId);
        return counter.incrementAndGet();
    }

    /**
     * Adiciona uma entidade e retorna a entidade com ID atribuído.
     */
    public static <T> T adicionar(T entity) {
        Class<T> entityClass = (Class<T>) entity.getClass();
        long id = proximoId(entityClass);
        try {
            entity.getClass().getMethod("setId", Long.class).invoke(entity, id);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao definir ID: " + e.getMessage(), e);
        }
        List<T> lista = carregar(entityClass);
        lista.add(entity);
        salvar(entityClass, lista);
        return entity;
    }

    /**
     * Atualiza uma entidade existente.
     */
    public static <T> T atualizar(T entity) {
        Class<T> entityClass = (Class<T>) entity.getClass();
        List<T> lista = carregar(entityClass);
        Long id = null;
        try {
            id = (Long) entity.getClass().getMethod("getId").invoke(entity);
        } catch (Exception e) {
            throw new RuntimeException("Falha ao obter ID: " + e.getMessage(), e);
        }
        boolean found = false;
        for (int i = 0; i < lista.size(); i++) {
            try {
                Long existingId = (Long) lista.get(i).getClass().getMethod("getId").invoke(lista.get(i));
                if (existingId != null && existingId.equals(id)) {
                    lista.set(i, entity);
                    found = true;
                    break;
                }
            } catch (Exception ignored) { }
        }
        if (!found) {
            throw new IllegalArgumentException("Entidade não encontrada para atualização: " + id);
        }
        salvar(entityClass, lista);
        return entity;
    }

    /**
     * Remove uma entidade por ID.
     */
    public static <T> boolean remover(Class<T> entityClass, Long id) {
        List<T> lista = carregar(entityClass);
        boolean removed = lista.removeIf(e -> {
            try {
                Long existingId = (Long) e.getClass().getMethod("getId").invoke(e);
                return existingId != null && existingId.equals(id);
            } catch (Exception ex) {
                return false;
            }
        });
        if (removed) {
            salvar(entityClass, lista);
        }
        return removed;
    }

    /**
     * Busca uma entidade por ID.
     */
    public static <T> T buscarPorId(Class<T> entityClass, Long id) {
        List<T> lista = carregar(entityClass);
        for (T e : lista) {
            try {
                Long existingId = (Long) e.getClass().getMethod("getId").invoke(e);
                if (existingId != null && existingId.equals(id)) {
                    return e;
                }
            } catch (Exception ignored) { }
        }
        return null;
    }

    /**
     * Busca a primeira entidade que corresponde ao predicado.
     */
    public static <T> T buscarPrimeiro(Class<T> entityClass, Predicate<T> predicate) {
        List<T> lista = carregar(entityClass);
        for (T e : lista) {
            if (predicate.test(e)) {
                return e;
            }
        }
        return null;
    }

    /**
     * Busca todas as entidades que correspondem ao predicado.
     */
    public static <T> List<T> buscarTodos(Class<T> entityClass, Predicate<T> predicate) {
        List<T> lista = carregar(entityClass);
        List<T> resultado = new ArrayList<>();
        for (T e : lista) {
            if (predicate.test(e)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    /**
     * Retorna todas as entidades de um tipo.
     */
    public static <T> List<T> listarTodos(Class<T> entityClass) {
        return carregar(entityClass);
    }

    /**
     * Conta o total de entidades de um tipo.
     */
    public static <T> int contar(Class<T> entityClass) {
        return carregar(entityClass).size();
    }

    /**
     * Limpa todos os dados de um tipo (para testes).
     */
    public static <T> void limpar(Class<T> entityClass) {
        salvar(entityClass, Collections.emptyList());
        ID_COUNTERS.remove(entityClass);
    }

    /**
     * Carrega dados de seed iniciais se o armazenamento estiver vazio.
     */
    public static void carregarSeedSeVazio() {
        // Usuarios
        if (contar(br.edu.ifba.rotaverse.model.Usuario.class) == 0) {
            carregarSeedUsuarios();
        }
        // Categorias
        if (contar(br.edu.ifba.rotaverse.model.CategoriaVeiculo.class) == 0) {
            carregarSeedCategorias();
        }
        // Veículos
        if (contar(br.edu.ifba.rotaverse.model.Veiculo.class) == 0) {
            carregarSeedVeiculos();
        }
        // Reservas
        if (contar(br.edu.ifba.rotaverse.model.Reserva.class) == 0) {
            carregarSeedReservas();
        }
        // Contratos
        if (contar(br.edu.ifba.rotaverse.model.Contrato.class) == 0) {
            carregarSeedContratos();
        }
        // Fila espera
        if (contar(br.edu.ifba.rotaverse.model.FilaEsperaItem.class) == 0) {
            carregarSeedFilaEspera();
        }
    }

    private static void carregarSeedUsuarios() {
        List<br.edu.ifba.rotaverse.model.Usuario> usuarios = new ArrayList<>();
        br.edu.ifba.rotaverse.model.Perfil[] perfis = br.edu.ifba.rotaverse.model.Perfil.values();

        // Clientes
        usuarios.add(criarUsuario(1L, 1L, "Marina Duarte", "482.101.733-10", "(77) 99110-2211", "marina.duarte@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        usuarios.add(criarUsuario(2L, 1L, "Carlos Menezes", "931.552.118-04", "(77) 99220-3311", "carlos.menezes@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        usuarios.add(criarUsuario(3L, 1L, "Rita Souza", "774.203.559-22", "(77) 99330-4411", "rita.souza@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        usuarios.add(criarUsuario(4L, 1L, "Ana Peixoto", "118.774.902-31", "(77) 99440-5511", "ana.peixoto@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        usuarios.add(criarUsuario(5L, 1L, "João Pedrosa", "605.910.337-58", "(77) 99550-6611", "joao.pedrosa@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        usuarios.add(criarUsuario(6L, 1L, "Bruno Tavares", "220.887.401-77", "(77) 99660-7711", "bruno.tavares@email.com", "123456", br.edu.ifba.rotaverse.model.Perfil.CLIENTE));
        // Atendente
        usuarios.add(criarUsuario(7L, 1L, "João Pedrosa", "712.334.908-45", "(77) 98660-4422", "atendente@rotaverse.com", "123456", br.edu.ifba.rotaverse.model.Perfil.ATENDENTE));
        // Gestão
        usuarios.add(criarUsuario(8L, 1L, "Gabriela Ferreira", "330.441.220-19", "(77) 99770-8811", "gestao@rotaverse.com", "123456", br.edu.ifba.rotaverse.model.Perfil.GESTAO));

        salvar(br.edu.ifba.rotaverse.model.Usuario.class, usuarios);
        System.out.println("[LocalStorage] Seed de usuários carregado: " + usuarios.size());
    }

    private static br.edu.ifba.rotaverse.model.Usuario criarUsuario(Long id, Long locadoraId, String nome, String documento,
                                                                   String telefone, String email, String senha,
                                                                   br.edu.ifba.rotaverse.model.Perfil perfil) {
        br.edu.ifba.rotaverse.model.Usuario u = new br.edu.ifba.rotaverse.model.Usuario();
        u.setId(id);
        u.setLocadoraId(locadoraId);
        u.setNome(nome);
        u.setDocumento(documento);
        u.setTelefone(telefone);
        u.setEmail(email);
        u.setSenha(senha);
        u.setPerfil(perfil);
        return u;
    }

    private static void carregarSeedCategorias() {
        List<br.edu.ifba.rotaverse.model.CategoriaVeiculo> categorias = new ArrayList<>();
        categorias.add(criarCategoria(1L, 1L, "Econômico", 89.00));
        categorias.add(criarCategoria(2L, 1L, "Sedan", 139.00));
        categorias.add(criarCategoria(3L, 1L, "SUV", 189.00));
        categorias.add(criarCategoria(4L, 1L, "Picape", 159.00));
        categorias.add(criarCategoria(5L, 1L, "Executivo", 329.00));
        salvar(br.edu.ifba.rotaverse.model.CategoriaVeiculo.class, categorias);
        System.out.println("[LocalStorage] Seed de categorias carregado: " + categorias.size());
    }

    private static br.edu.ifba.rotaverse.model.CategoriaVeiculo criarCategoria(Long id, Long locadoraId, String nome, double tarifaBase) {
        br.edu.ifba.rotaverse.model.CategoriaVeiculo c = new br.edu.ifba.rotaverse.model.CategoriaVeiculo();
        c.setId(id);
        c.setLocadoraId(locadoraId);
        c.setNome(nome);
        c.setTarifaBase(tarifaBase);
        return c;
    }

    private static void carregarSeedVeiculos() {
        List<br.edu.ifba.rotaverse.model.Veiculo> veiculos = new ArrayList<>();
        veiculos.add(criarVeiculo(1L, 1L, 1L, "RQV-4A87", "HB20 Sense", 2026, 89.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.MANUAL, 5, 18420, "hb20"));
        veiculos.add(criarVeiculo(2L, 1L, 2L, "FTZ-2B91", "Corolla Altis", 2025, 139.00, br.edu.ifba.rotaverse.model.StatusVeiculo.ALUGADO, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 48190, "corolla"));
        veiculos.add(criarVeiculo(3L, 1L, 3L, "PLC-5D22", "Compass Longitude", 2024, 189.00, br.edu.ifba.rotaverse.model.StatusVeiculo.ALUGADO, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 31640, "compass"));
        veiculos.add(criarVeiculo(4L, 1L, 5L, "BRU-3F70", "Sedan Executivo 530i", 2025, 329.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 12980, "sedan"));
        veiculos.add(criarVeiculo(5L, 1L, 4L, "JMP-8E46", "Toro Freedom", 2024, 159.00, br.edu.ifba.rotaverse.model.StatusVeiculo.MANUTENCAO, true, br.edu.ifba.rotaverse.model.Cambio.MANUAL, 5, 52730, "picape"));
        veiculos.add(criarVeiculo(6L, 1L, 1L, "QDA-1C33", "HB20 Sense", 2025, 89.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.MANUAL, 5, 26510, "hb20_b"));
        veiculos.add(criarVeiculo(7L, 1L, 2L, "VTR-7K21", "Corolla Altis", 2026, 139.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 7320, "corolla"));
        veiculos.add(criarVeiculo(8L, 1L, 3L, "QSD-9T44", "Compass Longitude", 2025, 189.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 15870, "compass"));
        veiculos.add(criarVeiculo(9L, 1L, 4L, "MBT-2H18", "Toro Freedom", 2025, 159.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.MANUAL, 5, 22140, "picape"));
        veiculos.add(criarVeiculo(10L, 1L, 1L, "ZKP-6L02", "HB20 Sense", 2024, 89.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.MANUAL, 5, 39880, "hb20"));
        veiculos.add(criarVeiculo(11L, 1L, 2L, "NXC-4R76", "Corolla Altis", 2024, 139.00, br.edu.ifba.rotaverse.model.StatusVeiculo.ALUGADO, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 44320, "corolla"));
        veiculos.add(criarVeiculo(12L, 1L, 3L, "LDS-7V59", "Compass Longitude", 2023, 189.00, br.edu.ifba.rotaverse.model.StatusVeiculo.ALUGADO, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 58210, "compass"));
        veiculos.add(criarVeiculo(13L, 1L, 5L, "KGT-5M31", "Sedan Executivo 530i", 2024, 329.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 27410, "sedan"));
        veiculos.add(criarVeiculo(14L, 1L, 1L, "PHB-3A18", "HB20 Sense", 2026, 89.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 3120, "hb20_b"));
        veiculos.add(criarVeiculo(15L, 1L, 4L, "TRL-9C40", "Toro Freedom", 2026, 159.00, br.edu.ifba.rotaverse.model.StatusVeiculo.DISPONIVEL, false, br.edu.ifba.rotaverse.model.Cambio.AUTOMATICO, 5, 2410, "picape"));
        salvar(br.edu.ifba.rotaverse.model.Veiculo.class, veiculos);
        System.out.println("[LocalStorage] Seed de veículos carregado: " + veiculos.size());
    }

    private static br.edu.ifba.rotaverse.model.Veiculo criarVeiculo(Long id, Long locadoraId, Long categoriaId, String placa, String modelo,
                                                                   int ano, double valorDiaria, br.edu.ifba.rotaverse.model.StatusVeiculo status,
                                                                   boolean precisaManutencao, br.edu.ifba.rotaverse.model.Cambio cambio,
                                                                   int lugares, int quilometragem, String imagem) {
        br.edu.ifba.rotaverse.model.Veiculo v = new br.edu.ifba.rotaverse.model.Veiculo();
        v.setId(id);
        v.setLocadoraId(locadoraId);
        v.setCategoriaId(categoriaId);
        v.setPlaca(placa);
        v.setModelo(modelo);
        v.setAno(ano);
        v.setValorDiaria(valorDiaria);
        v.setStatus(status);
        v.setPrecisaManutencao(precisaManutencao);
        v.setCambio(cambio);
        v.setLugares(lugares);
        v.setQuilometragem(quilometragem);
        v.setImagem(imagem);
        return v;
    }

    private static void carregarSeedReservas() {
        // Implementar se necessário - reservas serão criadas dinamicamente
        salvar(br.edu.ifba.rotaverse.model.Reserva.class, new ArrayList<>());
        System.out.println("[LocalStorage] Seed de reservas inicializado (vazio)");
    }

    private static void carregarSeedContratos() {
        salvar(br.edu.ifba.rotaverse.model.Contrato.class, new ArrayList<>());
        System.out.println("[LocalStorage] Seed de contratos inicializado (vazio)");
    }

    private static void carregarSeedFilaEspera() {
        salvar(br.edu.ifba.rotaverse.model.FilaEsperaItem.class, new ArrayList<>());
        System.out.println("[LocalStorage] Seed de fila de espera inicializado (vazio)");
    }
}