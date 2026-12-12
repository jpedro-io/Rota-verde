package br.edu.ifba.rotaverse.service;

import br.edu.ifba.rotaverse.dao.LocalContratoDAO;
import br.edu.ifba.rotaverse.dao.LocalReservaDAO;
import br.edu.ifba.rotaverse.dao.LocalUsuarioDAO;
import br.edu.ifba.rotaverse.dao.LocalVeiculoDAO;
import br.edu.ifba.rotaverse.dao.LocalStorage;
import br.edu.ifba.rotaverse.model.Cambio;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;
import br.edu.ifba.rotaverse.model.Cliente;
import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.RankingItem;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.model.StatusVeiculo;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.model.Veiculo;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;

/** Núcleo do sistema: listas, filas e prioridade */
public class LocadoraService {

    public static final long LOCADORA_ID = 1L;

    public static final double PROTECAO_BASICA = 44.00;

    private final LocalUsuarioDAO usuarioDAO = new LocalUsuarioDAO();
    private final LocalVeiculoDAO veiculoDAO = new LocalVeiculoDAO();
    private final LocalReservaDAO reservaDAO = new LocalReservaDAO();
    private final LocalContratoDAO contratoDAO = new LocalContratoDAO();

    // Estruturas em memória
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<CategoriaVeiculo> categorias = new ArrayList<>();
    private final List<Reserva> reservasAtivas = new ArrayList<>();
    private final List<Contrato> historico = new ArrayList<>();
    private final Map<Long, Deque<Reserva>> filasPorCategoria = new HashMap<>();
    private final Deque<Reserva> filaDeRetiradas = new ArrayDeque<>();

    private final List<Runnable> ouvintes = new ArrayList<>();

    // Carga inicial

    public LocadoraService() {
        // Inicializar LocalStorage e carregar seed data se necessário
        LocalStorage.inicializar();
        LocalStorage.carregarSeedSeVazio();
    }

    public void carregar() {
        clientes.clear();
        clientes.addAll(usuarioDAO.listarClientes(LOCADORA_ID));

        veiculos.clear();
        veiculos.addAll(veiculoDAO.listar(LOCADORA_ID));

        categorias.clear();
        categorias.addAll(veiculoDAO.listarCategorias(LOCADORA_ID));

        reservasAtivas.clear();
        reservasAtivas.addAll(reservaDAO.listarAtivas(LOCADORA_ID));

        historico.clear();
        historico.addAll(contratoDAO.listarTodos(LOCADORA_ID));

        montarFilas();
        montarFilaDeRetiradas();
    }

    private void montarFilas() {
        filasPorCategoria.clear();
        for (CategoriaVeiculo cat : categorias) {
            filasPorCategoria.put(cat.getId(), new ArrayDeque<>());
        }
        for (Reserva r : reservaDAO.listarFilas(LOCADORA_ID)) {
            filasPorCategoria.computeIfAbsent(r.getCategoriaId(), k -> new ArrayDeque<>()).addLast(r);
        }
    }

    private void montarFilaDeRetiradas() {
        filaDeRetiradas.clear();
        reservasAtivas.stream()
                .filter(r -> r.getStatus() == StatusReserva.CONFIRMADA && !isRetiradaFeita(r))
                .sorted(Comparator.comparing(Reserva::getInicio))
                .forEach(filaDeRetiradas::addLast);
    }

    public void adicionarOuvinte(Runnable ouvinte) { ouvintes.add(ouvinte); }

    private void notificar() {
        for (Runnable r : ouvintes) r.run();
    }

    private void atualizarTudo() {
        carregar();
        notificar();
    }

    // Autenticação

    public Usuario autenticar(Perfil perfil, String login, String senha) {
        return usuarioDAO.autenticar(perfil, login, senha);
    }

    // Clientes (lista dinâmica)

    public Cliente cadastrarCliente(String nome, String documento, String telefone, String email) {
        Cliente novo = usuarioDAO.cadastrarCliente(nome, documento, telefone, email);
        atualizarTudo();
        return novo;
    }

    // Novos usuários (ATENDENTE/GESTÃO) — estende cadastrarCliente para aceitar perfil
    public Usuario cadastrarUsuario(Perfil perfil, String nome, String documento, String email) {
        Usuario novo = new Usuario();
        novo.setLocadoraId(LOCADORA_ID);
        novo.setNome(nome);
        novo.setDocumento(documento);
        novo.setEmail(email);
        novo.setPerfil(perfil);
        // telefone não existe em Usuario (só em Cliente) - omitido
        // senha é inserida pelo UsuarioDAO.cadastrarUsuario() no SQL via parâmetro
        usuarioDAO.cadastrarUsuario(novo, "123456");
        atualizarTudo();
        return novo;
    }

    public List<Cliente> getClientes() { return clientes; }

    public Cliente buscarClientePorId(Long id) {
        for (Cliente c : clientes) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public Cliente buscarClientePorDocumento(String documento) {
        for (Cliente c : clientes) {
            if (c.getDocumento().equals(documento)) return c;
        }
        return null;
    }

    public long contarLocacoesDoCliente(Long clienteId) {
        long total = 0;
        for (Contrato ct : historico) {
            if (ct.getClienteId().equals(clienteId)) total++;
        }
        return total;
    }

    public List<RankingItem> identificarClientesComMaisLocacoes() {
        return contratoDAO.clientesComMaisLocacoes(LOCADORA_ID, 6);
    }

    // Veículos (lista dinâmica + status)

    public List<Veiculo> getVeiculos() { return veiculos; }

    public List<CategoriaVeiculo> getCategorias() { return categorias; }

    public CategoriaVeiculo buscarCategoria(Long id) {
        for (CategoriaVeiculo c : categorias) {
            if (c.getId().equals(id)) return c;
        }
        return null;
    }

    public Veiculo buscarVeiculoPorId(Long id) {
        for (Veiculo v : veiculos) {
            if (v.getId().equals(id)) return v;
        }
        return null;
    }

    public List<Veiculo> buscarVeiculosPorCategoria(String categoria) {
        List<Veiculo> encontrados = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.getCategoriaNome().equalsIgnoreCase(categoria)) encontrados.add(v);
        }
        return encontrados;
    }

    public List<Veiculo> veiculosPorStatus(StatusVeiculo status) {
        List<Veiculo> lista = new ArrayList<>();
        for (Veiculo v : veiculos) {
            if (v.getStatus() == status) lista.add(v);
        }
        return lista;
    }

    public Veiculo cadastrarVeiculo(String placa, String modelo, int ano, Long categoriaId,
                                    double valorDiaria, Cambio cambio, int lugares) {
        CategoriaVeiculo cat = buscarCategoria(categoriaId);
        Veiculo v = new Veiculo();
        v.setLocadoraId(LOCADORA_ID);
        v.setCategoriaId(categoriaId);
        v.setCategoriaNome(cat == null ? "" : cat.getNome());
        v.setPlaca(placa.toUpperCase());
        v.setModelo(modelo);
        v.setAno(ano);
        v.setValorDiaria(valorDiaria);
        v.setStatus(StatusVeiculo.DISPONIVEL);
        v.setCambio(cambio);
        v.setLugares(lugares);
        v.setImagem(imagemPorModelo(modelo, cat == null ? "" : cat.getNome()));
        veiculoDAO.inserir(v);
        atualizarTudo();
        return v;
    }

    public CategoriaVeiculo cadastrarCategoria(String nome, double tarifaBase) {
        CategoriaVeiculo cat = new CategoriaVeiculo(LOCADORA_ID, nome, tarifaBase);
        veiculoDAO.inserirCategoria(cat);
        atualizarTudo();
        return cat;
    }

    public void alterarStatusVeiculo(Long veiculoId, StatusVeiculo status) {
        Veiculo v = buscarVeiculoPorId(veiculoId);
        if (v == null) return;
        boolean manutencao = status == StatusVeiculo.MANUTENCAO;
        veiculoDAO.atualizarStatus(veiculoId, status, manutencao);
        atualizarTudo();
    }

    public void definirNecessidadeManutencao(Long veiculoId, boolean precisa) {
        Veiculo v = buscarVeiculoPorId(veiculoId);
        if (v == null) return;
        StatusVeiculo novo = precisa ? StatusVeiculo.MANUTENCAO : StatusVeiculo.DISPONIVEL;
        veiculoDAO.atualizarStatus(veiculoId, novo, precisa);
        atualizarTudo();
    }

    public long contarUtilizacoesDoVeiculo(Long veiculoId) {
        long total = 0;
        for (Contrato ct : historico) {
            if (ct.getVeiculoId().equals(veiculoId)) total++;
        }
        return total;
    }

    public List<RankingItem> identificarVeiculosMaisUtilizados() {
        return contratoDAO.veiculosMaisUtilizados(LOCADORA_ID, 5);
    }

    // Disponibilidade (fila de prioridade)

    public boolean existeConflitoDePeriodo(Long veiculoId, LocalDateTime inicio, LocalDateTime fim) {
        for (Reserva r : reservasAtivas) {
            if (r.getVeiculoId() == null || !r.getVeiculoId().equals(veiculoId)) continue;
            if (r.getStatus() == StatusReserva.CANCELADA) continue;
            boolean sobreposicao = inicio.isBefore(r.getFim()) && fim.isAfter(r.getInicio());
            if (sobreposicao) return true;
        }
        return false;
    }

    public boolean verificarDisponibilidade(Long veiculoId, LocalDateTime inicio, LocalDateTime fim) {
        Veiculo v = buscarVeiculoPorId(veiculoId);
        if (v == null) return false;
        if (v.getStatus() == StatusVeiculo.MANUTENCAO || v.isPrecisaManutencao()) return false;
        return !existeConflitoDePeriodo(veiculoId, inicio, fim);
    }

    public PriorityQueue<Veiculo> buscarDisponiveisPorCategoria(Long categoriaId,
                                                                LocalDateTime inicio,
                                                                LocalDateTime fim) {
        PriorityQueue<Veiculo> fila = new PriorityQueue<>();
        for (Veiculo v : veiculos) {
            if (categoriaId != null && !v.getCategoriaId().equals(categoriaId)) continue;
            if (v.getStatus() == StatusVeiculo.MANUTENCAO || v.isPrecisaManutencao()) continue;
            if (existeConflitoDePeriodo(v.getId(), inicio, fim)) continue;
            fila.add(v);
        }
        return fila;
    }

    public List<Veiculo> disponiveisNoPeriodo(Long categoriaId, LocalDateTime inicio, LocalDateTime fim) {
        return new ArrayList<>(buscarDisponiveisPorCategoria(categoriaId, inicio, fim));
    }

    public Veiculo associarVeiculoAutomaticamente(Long categoriaId, LocalDateTime inicio, LocalDateTime fim) {
        PriorityQueue<Veiculo> fila = buscarDisponiveisPorCategoria(categoriaId, inicio, fim);
        return fila.poll();
    }

    // Reservas, fila FIFO e promoção

    public List<Reserva> getReservasAtivas() { return reservasAtivas; }

    public List<Reserva> reservasDoCliente(Long clienteId) {
        List<Reserva> lista = new ArrayList<>();
        for (Reserva r : reservasAtivas) {
            if (r.getClienteId().equals(clienteId)) lista.add(r);
        }
        lista.sort(Comparator.comparing(Reserva::getInicio));
        return lista;
    }

    public Reserva solicitarReservaPorVeiculo(Long clienteId, Long veiculoId,
                                              LocalDateTime inicio, LocalDateTime fim) {
        Veiculo v = buscarVeiculoPorId(veiculoId);
        if (v == null) throw new IllegalArgumentException("Veículo não encontrado.");
        if (!verificarDisponibilidade(veiculoId, inicio, fim)) {
            throw new IllegalStateException("O veículo " + v.getPlaca() + " não está livre nesse período.");
        }
        Reserva r = new Reserva();
        r.setLocadoraId(LOCADORA_ID);
        r.setClienteId(clienteId);
        r.setClienteNome(nomeCliente(clienteId));
        r.setVeiculoId(veiculoId);
        r.setVeiculoPlaca(v.getPlaca());
        r.setVeiculoModelo(v.getModelo());
        r.setVeiculoImagem(v.getImagem());
        r.setCategoriaId(v.getCategoriaId());
        r.setCategoriaNome(v.getCategoriaNome());
        r.setInicio(inicio);
        r.setFim(fim);
        r.setStatus(StatusReserva.CONFIRMADA);
        r.setOrdemSolicitacao(LocalDateTime.now());
        reservaDAO.inserir(r);
        atualizarTudo();
        return r;
    }

    public Reserva solicitarReservaPorCategoria(Long clienteId, Long categoriaId,
                                                LocalDateTime inicio, LocalDateTime fim) {
        CategoriaVeiculo cat = buscarCategoria(categoriaId);
        if (cat == null) throw new IllegalArgumentException("Categoria não encontrada.");

        Reserva r = new Reserva();
        r.setLocadoraId(LOCADORA_ID);
        r.setClienteId(clienteId);
        r.setClienteNome(nomeCliente(clienteId));
        r.setCategoriaId(categoriaId);
        r.setCategoriaNome(cat.getNome());
        r.setInicio(inicio);
        r.setFim(fim);
        r.setOrdemSolicitacao(LocalDateTime.now());

        Veiculo escolhido = associarVeiculoAutomaticamente(categoriaId, inicio, fim);
        if (escolhido == null) {
            r.setStatus(StatusReserva.ESPERA);
            reservaDAO.inserir(r);
            adicionarNaFilaDeEspera(r.getId());
            atualizarTudo();
            return buscarReservaPorId(r.getId());
        }
        r.setVeiculoId(escolhido.getId());
        r.setVeiculoPlaca(escolhido.getPlaca());
        r.setVeiculoModelo(escolhido.getModelo());
        r.setVeiculoImagem(escolhido.getImagem());
        r.setStatus(StatusReserva.CONFIRMADA);
        reservaDAO.inserir(r);
        atualizarTudo();
        return buscarReservaPorId(r.getId());
    }

    public Reserva buscarReservaPorId(Long id) {
        for (Reserva r : reservasAtivas) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }

    public void adicionarNaFilaDeEspera(Long reservaId) {
        Reserva r = buscaReserva(reservaId);
        if (r == null) return;
        reservaDAO.entrarNaFila(r.getCategoriaId(), reservaId);
        filasPorCategoria.computeIfAbsent(r.getCategoriaId(), k -> new ArrayDeque<>()).addLast(r);
    }

    private Reserva buscaReserva(Long reservaId) {
        Reserva encontrada = buscarReservaPorId(reservaId);
        if (encontrada != null) return encontrada;
        for (Deque<Reserva> fila : filasPorCategoria.values()) {
            for (Reserva r : fila) {
                if (r.getId().equals(reservaId)) return r;
            }
        }
        return null;
    }

    public Deque<Reserva> filaDaCategoria(Long categoriaId) {
        return filasPorCategoria.getOrDefault(categoriaId, new ArrayDeque<>());
    }

    public List<Reserva> consultarFilaDaCategoria(Long categoriaId) {
        return new ArrayList<>(filaDaCategoria(categoriaId));
    }

    public Reserva consultarPrimeiraReservaDaFila(Long categoriaId) {
        return filaDaCategoria(categoriaId).peekFirst();
    }

    public int consultarPosicaoNaFila(Long reservaId) {
        for (Deque<Reserva> fila : filasPorCategoria.values()) {
            int posicao = 1;
            for (Reserva r : fila) {
                if (r.getId().equals(reservaId)) return posicao;
                posicao++;
            }
        }
        return 0;
    }

    public int tamanhoDaFila(Long categoriaId) {
        return filaDaCategoria(categoriaId).size();
    }

    public int totalReservasEmFila() {
        int total = 0;
        for (Deque<Reserva> fila : filasPorCategoria.values()) total += fila.size();
        return total;
    }

    public boolean isRetiradaFeita(Reserva r) {
        for (Contrato ct : historico) {
            if (ct.getReservaId().equals(r.getId()) && ct.getMomentoRetirada() != null) return true;
        }
        return false;
    }

    public ResultadoCancelamento cancelarReserva(Long reservaId) {
        Reserva r = buscaReserva(reservaId);
        if (r == null) throw new IllegalArgumentException("Reserva não encontrada.");
        if (isRetiradaFeita(r)) {
            throw new IllegalStateException("Cancelamento permitido apenas antes da retirada do veículo.");
        }
        boolean estavaNaFila = r.getStatus() == StatusReserva.ESPERA;
        Long veiculoLiberado = r.getVeiculoId();
        Long categoria = r.getCategoriaId();

        reservaDAO.atualizarStatus(reservaId, StatusReserva.CANCELADA);
        if (estavaNaFila) {
            reservaDAO.sairDaFila(reservaId);
            reservaDAO.reordenarFila(categoria);
        }
        if (veiculoLiberado != null) {
            liberarVeiculoDaReserva(veiculoLiberado);
        }
        Reserva promovida = promoverProximaReserva(categoria);
        atualizarTudo();

        String mensagem = veiculoLiberado == null
                ? "Reserva cancelada. Sua posição na fila foi liberada."
                : "Reserva cancelada. O veículo foi liberado imediatamente.";
        if (promovida != null) {
            mensagem += " " + promovida.getClienteNome() + " foi promovido da fila.";
        }
        return new ResultadoCancelamento(mensagem, promovida);
    }

    public void liberarVeiculoDaReserva(Long veiculoId) {
        Veiculo v = buscarVeiculoPorId(veiculoId);
        if (v == null) return;
        if (v.isPrecisaManutencao() || v.getStatus() == StatusVeiculo.MANUTENCAO) return;
        veiculoDAO.atualizarStatus(veiculoId, StatusVeiculo.DISPONIVEL, false);
    }

    public Reserva promoverProximaReserva(Long categoriaId) {
        Deque<Reserva> fila = filaDaCategoria(categoriaId);
        if (fila.isEmpty()) return null;
        Reserva proxima = fila.pollFirst();
        Veiculo veiculo = associarVeiculoAutomaticamente(categoriaId, proxima.getInicio(), proxima.getFim());
        if (veiculo == null) {
            fila.addFirst(proxima);
            return null;
        }
        reservaDAO.atualizarVeiculo(proxima.getId(), veiculo.getId());
        reservaDAO.atualizarStatus(proxima.getId(), StatusReserva.CONFIRMADA);
        reservaDAO.sairDaFila(proxima.getId());
        reservaDAO.reordenarFila(categoriaId);
        proxima.setVeiculoId(veiculo.getId());
        proxima.setVeiculoPlaca(veiculo.getPlaca());
        proxima.setVeiculoModelo(veiculo.getModelo());
        proxima.setVeiculoImagem(veiculo.getImagem());
        proxima.setStatus(StatusReserva.CONFIRMADA);
        return proxima;
    }

    public void confirmarReserva(Long reservaId, Long veiculoId) {
        reservaDAO.atualizarVeiculo(reservaId, veiculoId);
        reservaDAO.atualizarStatus(reservaId, StatusReserva.CONFIRMADA);
        reservaDAO.sairDaFila(reservaId);
        Reserva r = buscarReservaPorId(reservaId);
        if (r != null) {
            reservaDAO.reordenarFila(r.getCategoriaId());
        }
        atualizarTudo();
    }

    // Retirada (fila FIFO do balcão)

    public List<Reserva> retiradasDoDia() {
        List<Reserva> lista = new ArrayList<>(filaDeRetiradas);
        return lista;
    }

    public Reserva consultarProximaRetirada() {
        return filaDeRetiradas.peekFirst();
    }

    public List<Reserva> retiradasDeHoje() {
        List<Reserva> lista = new ArrayList<>();
        for (Reserva r : filaDeRetiradas) {
            if (r.getInicio().toLocalDate().equals(LocalDate.now())) lista.add(r);
            else if (r.getInicio().toLocalDate().isBefore(LocalDate.now())) lista.add(r);
        }
        return lista;
    }

    public int retiradasPendentesHoje() {
        return retiradasDeHoje().size();
    }

    public Contrato registrarRetirada(Long reservaId, String checklist) {
        Reserva r = buscaReserva(reservaId);
        if (r == null) throw new IllegalArgumentException("Reserva não encontrada.");
        if (r.getVeiculoId() == null) throw new IllegalStateException("Reserva sem veículo associado.");
        if (r.getStatus() != StatusReserva.CONFIRMADA) {
            throw new IllegalStateException("Somente reservas confirmadas podem ser retiradas.");
        }
        Veiculo v = buscarVeiculoPorId(r.getVeiculoId());
        Contrato ct = new Contrato();
        ct.setReservaId(r.getId());
        ct.setClienteId(r.getClienteId());
        ct.setVeiculoId(v.getId());
        ct.setMomentoRetirada(LocalDateTime.now());
        ct.setTarifaDiaria(v.getValorDiaria());
        ct.setChecklistSaida(checklist);
        contratoDAO.inserir(ct);
        veiculoDAO.atualizarStatus(v.getId(), StatusVeiculo.ALUGADO, false);
        atualizarTudo();
        return ct;
    }

    // Devolução, valor do contrato e promoção da fila

    public List<Contrato> contratosAtivos() {
        List<Contrato> lista = new ArrayList<>();
        for (Contrato ct : historico) {
            if (!ct.isFinalizado()) lista.add(ct);
        }
        lista.sort(Comparator.comparing(Contrato::getMomentoRetirada));
        return lista;
    }

    public List<Contrato> getHistorico() { return historico; }

    public List<Contrato> historicoDoCliente(Long clienteId) {
        List<Contrato> lista = new ArrayList<>();
        for (Contrato ct : historico) {
            if (ct.getClienteId().equals(clienteId) && ct.isFinalizado()) lista.add(ct);
        }
        return lista;
    }

    public static double calcularValorTotal(LocalDateTime retirada, LocalDateTime devolucao, double tarifaDiaria) {
        long horas = Duration.between(retirada, devolucao).toHours();
        long diarias = Math.max(1, (horas + 23) / 24);
        return diarias * tarifaDiaria;
    }

    public static int calcularDiarias(LocalDateTime inicio, LocalDateTime fim) {
        long horas = Duration.between(inicio, fim).toHours();
        return (int) Math.max(1, (horas + 23) / 24);
    }

    public Contrato registrarDevolucao(Long contratoId, int quilometragem, String combustivel,
                                      boolean avaria, double franquia, String observacao) {
        Contrato ct = null;
        for (Contrato c : historico) {
            if (c.getId().equals(contratoId)) ct = c;
        }
        if (ct == null) throw new IllegalArgumentException("Contrato não encontrado.");
        if (ct.isFinalizado()) throw new IllegalStateException("Contrato já encerrado.");

        LocalDateTime agora = LocalDateTime.now();
        double total = calcularValorTotal(ct.getMomentoRetirada(), agora, ct.getTarifaDiaria());
        if (avaria) total += franquia;

        ct.setMomentoDevolucao(agora);
        ct.setValorTotal(total);
        ct.setQuilometragemDevolucao(quilometragem);
        ct.setCombustivelDevolucao(combustivel);
        ct.setAvaria(avaria);
        ct.setFranquiaAvaria(avaria ? franquia : 0);
        ct.setObservacao(observacao);
        contratoDAO.registrarDevolucao(ct);

        if (quilometragem > 0) veiculoDAO.atualizarQuilometragem(ct.getVeiculoId(), quilometragem);

        // A reserva que originou o contrato passa a finalizada
        reservaDAO.atualizarStatus(ct.getReservaId(), StatusReserva.FINALIZADA);

        Veiculo v = buscarVeiculoPorId(ct.getVeiculoId());
        Long categoria = v == null ? null : v.getCategoriaId();

        if (avaria) {
            veiculoDAO.atualizarStatus(ct.getVeiculoId(), StatusVeiculo.MANUTENCAO, true);
        } else {
            veiculoDAO.atualizarStatus(ct.getVeiculoId(), StatusVeiculo.DISPONIVEL, false);
            if (categoria != null) promoverProximaReserva(categoria);
        }
        atualizarTudo();
        return ct;
    }

    // Indicadores (telas A1, G1 e G2)

    public int devolucoesPendentesHoje() {
        int total = 0;
        for (Contrato ct : contratosAtivos()) {
            if (ct.getMomentoDevolucao() == null) total++;
        }
        return total;
    }

    public int avariasAbertas() {
        int total = 0;
        for (Veiculo v : veiculos) {
            if (v.isPrecisaManutencao()) total++;
        }
        return total;
    }

    public int alugueisAtivos() { return contratosAtivos().size(); }

    public double receitaDoMes() { return contratoDAO.receitaDoMes(LOCADORA_ID); }

    public Map<String, Long> locacoesPorCategoria() { return contratoDAO.locacoesPorCategoria(LOCADORA_ID); }

    public long totalLocacoes() {
        long total = 0;
        for (Contrato ct : historico) {
            if (ct.isFinalizado()) total++;
        }
        return total;
    }

    public int utilizacaoDaFrota() {
        if (veiculos.isEmpty()) return 0;
        long alugados = 0;
        for (Veiculo v : veiculos) {
            if (v.getStatus() == StatusVeiculo.ALUGADO) alugados++;
        }
        return (int) Math.round(100.0 * alugados / veiculos.size());
    }

    public Map<String, Integer> situacaoDaFrota() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        mapa.put("Disponíveis", veiculosPorStatus(StatusVeiculo.DISPONIVEL).size());
        mapa.put("Alugados", veiculosPorStatus(StatusVeiculo.ALUGADO).size());
        mapa.put("Manutenção", veiculosPorStatus(StatusVeiculo.MANUTENCAO).size());
        return mapa;
    }

    public String nomeCliente(Long clienteId) {
        Cliente c = buscarClientePorId(clienteId);
        return c == null ? "Cliente" : c.getNome();
    }

    // Apoio

    public static double estimativa(int diarias, double tarifa) {
        return diarias * tarifa + PROTECAO_BASICA;
    }

    public static LocalDateTime inicioPadrao() {
        return LocalDate.now().plusDays(1).atTime(LocalTime.of(10, 0));
    }

    public static LocalDateTime fimPadrao(int diarias) {
        return LocalDate.now().plusDays(1 + diarias).atTime(LocalTime.of(10, 0));
    }

    public static class ResultadoCancelamento {
        private final String mensagem;
        private final Reserva promovida;

        public ResultadoCancelamento(String mensagem, Reserva promovida) {
            this.mensagem = mensagem;
            this.promovida = promovida;
        }

        public String getMensagem() { return mensagem; }
        public Reserva getPromovida() { return promovida; }
    }

    private String imagemPorModelo(String modelo, String categoria) {
        String m = (modelo == null ? "" : modelo).toLowerCase();
        if (m.contains("compass")) return "compass";
        if (m.contains("corolla")) return "corolla";
        if (m.contains("toro")) return "picape";
        if (m.contains("hb20") || m.contains("onix") || m.contains("hatch")) return "hb20";
        if (m.contains("530") || m.contains("execut")) return "sedan";
        switch (categoria == null ? "" : categoria) {
            case "SUV": return "compass";
            case "Sedan": return "corolla";
            case "Picape": return "picape";
            case "Executivo": return "sedan";
            default: return "hb20";
        }
    }
}
