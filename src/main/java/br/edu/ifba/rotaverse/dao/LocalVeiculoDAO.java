package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.Cambio;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;
import br.edu.ifba.rotaverse.model.StatusVeiculo;
import br.edu.ifba.rotaverse.model.Veiculo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** DAO de veículos e categorias usando armazenamento local JSON */
public class LocalVeiculoDAO {

    public List<Veiculo> listar(long locadoraId) {
        List<Veiculo> veiculos = LocalStorage.buscarTodos(Veiculo.class, v ->
            v.getLocadoraId() != null && v.getLocadoraId().equals(locadoraId)
        );
        // Enriquecer com nome da categoria
        for (Veiculo v : veiculos) {
            CategoriaVeiculo cat = buscarCategoriaPorId(v.getCategoriaId());
            if (cat != null) {
                v.setCategoriaNome(cat.getNome());
            }
        }
        veiculos.sort(Comparator.comparing(Veiculo::getValorDiaria).thenComparing(Veiculo::getPlaca));
        return veiculos;
    }

    public List<CategoriaVeiculo> listarCategorias(long locadoraId) {
        return LocalStorage.buscarTodos(CategoriaVeiculo.class, c ->
            c.getLocadoraId() != null && c.getLocadoraId().equals(locadoraId)
        );
    }

    public CategoriaVeiculo buscarCategoriaPorId(Long id) {
        return LocalStorage.buscarPorId(CategoriaVeiculo.class, id);
    }

    public Veiculo inserir(Veiculo v) {
        return LocalStorage.adicionar(v);
    }

    public CategoriaVeiculo inserirCategoria(CategoriaVeiculo cat) {
        return LocalStorage.adicionar(cat);
    }

    public void atualizarStatus(long veiculoId, StatusVeiculo status, boolean precisaManutencao) {
        Veiculo v = LocalStorage.buscarPorId(Veiculo.class, veiculoId);
        if (v != null) {
            v.setStatus(status);
            v.setPrecisaManutencao(precisaManutencao);
            LocalStorage.atualizar(v);
        }
    }

    public void atualizarQuilometragem(long veiculoId, int km) {
        Veiculo v = LocalStorage.buscarPorId(Veiculo.class, veiculoId);
        if (v != null) {
            v.setQuilometragem(km);
            LocalStorage.atualizar(v);
        }
    }

    public Veiculo buscarPorId(Long id) {
        return LocalStorage.buscarPorId(Veiculo.class, id);
    }

    public Veiculo buscarPorPlaca(String placa) {
        return LocalStorage.buscarPrimeiro(Veiculo.class, v ->
            v.getPlaca() != null && v.getPlaca().equalsIgnoreCase(placa)
        );
    }

    public List<Veiculo> buscarPorCategoria(Long categoriaId) {
        return LocalStorage.buscarTodos(Veiculo.class, v ->
            v.getCategoriaId() != null && v.getCategoriaId().equals(categoriaId)
        );
    }

    public List<Veiculo> buscarDisponiveis(Long categoriaId) {
        return LocalStorage.buscarTodos(Veiculo.class, v ->
            v.getCategoriaId() != null && v.getCategoriaId().equals(categoriaId) &&
            v.isDisponivel()
        );
    }

    public void atualizar(Veiculo v) {
        LocalStorage.atualizar(v);
    }

    public void atualizarCategoria(CategoriaVeiculo cat) {
        LocalStorage.atualizar(cat);
    }

    public void removerVeiculo(Long id) {
        LocalStorage.remover(Veiculo.class, id);
    }

    public void removerCategoria(Long id) {
        LocalStorage.remover(CategoriaVeiculo.class, id);
    }
}