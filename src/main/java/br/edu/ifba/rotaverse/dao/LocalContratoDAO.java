package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.RankingItem;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.model.Veiculo;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** DAO de contratos e relatórios usando armazenamento local JSON */
public class LocalContratoDAO {

    public List<Contrato> listarTodos(long locadoraId) {
        List<Contrato> contratos = LocalStorage.listarTodos(Contrato.class);
        List<Contrato> filtrados = new ArrayList<>();
        for (Contrato ct : contratos) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
            if (v != null && v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)) {
                enriquecerContrato(ct);
                filtrados.add(ct);
            }
        }
        filtrados.sort(Comparator.comparing(Contrato::getMomentoRetirada).reversed());
        return filtrados;
    }

    public List<Contrato> listarDoCliente(long clienteId) {
        List<Contrato> contratos = LocalStorage.buscarTodos(Contrato.class, ct ->
            ct.getClienteId() != null && ct.getClienteId().equals(clienteId)
        );
        for (Contrato ct : contratos) {
            enriquecerContrato(ct);
        }
        contratos.sort(Comparator.comparing(Contrato::getMomentoRetirada).reversed());
        return contratos;
    }

    public Contrato inserir(Contrato ct) {
        return LocalStorage.adicionar(ct);
    }

    public void registrarDevolucao(Contrato ct) {
        LocalStorage.atualizar(ct);
    }

    public void atualizar(Contrato ct) {
        LocalStorage.atualizar(ct);
    }

    public Contrato buscarPorId(Long id) {
        Contrato ct = LocalStorage.buscarPorId(Contrato.class, id);
        if (ct != null) enriquecerContrato(ct);
        return ct;
    }

    // Relatórios (telas G1 e G2)

    public List<RankingItem> veiculosMaisUtilizados(long locadoraId, int limite) {
        List<Veiculo> veiculos = LocalStorage.buscarTodos(Veiculo.class, v ->
            v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)
        );
        List<Contrato> contratos = LocalStorage.listarTodos(Contrato.class);

        // Contar utilizações por veículo
        Map<Long, Long> contagem = new java.util.HashMap<>();
        for (Contrato ct : contratos) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
            if (v != null && v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)) {
                contagem.merge(ct.getVeiculoId(), 1L, Long::sum);
            }
        }

        List<RankingItem> lista = new ArrayList<>();
        for (Veiculo v : veiculos) {
            Long total = contagem.getOrDefault(v.getId(), 0L);
            if (total > 0) {
                CategoriaVeiculo cat = LocalStorage.buscarPorId(CategoriaVeiculo.class, v.getCategoriaId());
                String categoriaNome = cat != null ? cat.getNome() : "";
                lista.add(new RankingItem(v.getModelo(),
                        v.getPlaca() + " · " + categoriaNome,
                        total, "loc.", v.getImagem(), null));
            }
        }
        lista.sort(Comparator.comparingLong(RankingItem::getQuantidade).reversed()
                .thenComparing(RankingItem::getTitulo));
        if (lista.size() > limite) {
            lista = lista.subList(0, limite);
        }
        return lista;
    }

    public List<RankingItem> clientesComMaisLocacoes(long locadoraId, int limite) {
        List<Usuario> usuarios = LocalStorage.buscarTodos(Usuario.class, u ->
            u.getLocadoraId() != null && u.getLocadoraId().equals(locadoraId) &&
            u.getPerfil() == br.edu.ifba.rotaverse.model.Perfil.CLIENTE
        );
        List<Contrato> contratos = LocalStorage.listarTodos(Contrato.class);

        Map<Long, Long> contagem = new java.util.HashMap<>();
        for (Contrato ct : contratos) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
            if (v != null && v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)) {
                contagem.merge(ct.getClienteId(), 1L, Long::sum);
            }
        }

        List<RankingItem> lista = new ArrayList<>();
        for (Usuario u : usuarios) {
            Long total = contagem.getOrDefault(u.getId(), 0L);
            if (total > 0) {
                String sub = "cliente";
                if (u.getCriadoEm() != null) {
                    sub = "cliente desde " + u.getCriadoEm().getYear();
                }
                lista.add(new RankingItem(u.getNome(), sub, total, "loc.", null, u.getIniciais()));
            }
        }
        lista.sort(Comparator.comparingLong(RankingItem::getQuantidade).reversed()
                .thenComparing(RankingItem::getTitulo));
        if (lista.size() > limite) {
            lista = lista.subList(0, limite);
        }
        return lista;
    }

    public Map<String, Long> locacoesPorCategoria(long locadoraId) {
        List<CategoriaVeiculo> categorias = LocalStorage.buscarTodos(CategoriaVeiculo.class, c ->
            c.getLocadoraId() != null && c.getLocadoraId().equals(locadoraId)
        );
        List<Contrato> contratos = LocalStorage.listarTodos(Contrato.class);

        Map<Long, Long> contagemPorCategoria = new java.util.HashMap<>();
        for (Contrato ct : contratos) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
            if (v != null && v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)) {
                contagemPorCategoria.merge(v.getCategoriaId(), 1L, Long::sum);
            }
        }

        Map<String, Long> mapa = new LinkedHashMap<>();
        categorias.sort(Comparator.comparingDouble(CategoriaVeiculo::getTarifaBase));
        for (CategoriaVeiculo cat : categorias) {
            mapa.put(cat.getNome(), contagemPorCategoria.getOrDefault(cat.getId(), 0L));
        }
        return mapa;
    }

    public double receitaDoMes(long locadoraId) {
        List<Contrato> contratos = LocalStorage.listarTodos(Contrato.class);
        LocalDate agora = LocalDate.now();
        double total = 0;
        for (Contrato ct : contratos) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
            if (v != null && v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)) {
                if (ct.getMomentoDevolucao() != null && ct.getValorTotal() != null) {
                    LocalDate devolucao = ct.getMomentoDevolucao().toLocalDate();
                    if (devolucao.getMonth() == agora.getMonth() && devolucao.getYear() == agora.getYear()) {
                        total += ct.getValorTotal();
                    }
                }
            }
        }
        return total;
    }

    private void enriquecerContrato(Contrato ct) {
        Usuario u = LocalStorage.buscarPorId(Usuario.class, ct.getClienteId());
        if (u != null) {
            ct.setClienteNome(u.getNome());
        }
        Veiculo v = LocalStorage.buscarPorId(Veiculo.class, ct.getVeiculoId());
        if (v != null) {
            ct.setVeiculoPlaca(v.getPlaca());
            ct.setVeiculoModelo(v.getModelo());
            ct.setVeiculoImagem(v.getImagem());
        }
    }
}