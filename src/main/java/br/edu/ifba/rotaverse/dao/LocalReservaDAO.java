package br.edu.ifba.rotaverse.dao;

import br.edu.ifba.rotaverse.model.FilaEsperaItem;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.model.Veiculo;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** DAO de reservas e fila de espera usando armazenamento local JSON */
public class LocalReservaDAO {

    public List<Reserva> listarAtivas(long locadoraId) {
        List<Reserva> reservas = LocalStorage.buscarTodos(Reserva.class, r ->
            r.getLocadoraId() != null && r.getLocadoraId().equals(locadoraId) &&
            (r.getStatus() == StatusReserva.CONFIRMADA || r.getStatus() == StatusReserva.ESPERA)
        );
        enriquecerReservas(reservas);
        reservas.sort(Comparator.comparing(Reserva::getInicio));
        return reservas;
    }

    public List<Reserva> listarDoCliente(long clienteId) {
        List<Reserva> reservas = LocalStorage.buscarTodos(Reserva.class, r ->
            r.getClienteId() != null && r.getClienteId().equals(clienteId)
        );
        enriquecerReservas(reservas);
        reservas.sort(Comparator.comparing(Reserva::getInicio).reversed());
        return reservas;
    }

    public List<Reserva> listarFila(long categoriaId) {
        List<FilaEsperaItem> filaItens = LocalStorage.buscarTodos(FilaEsperaItem.class, f ->
            f.getCategoriaId() != null && f.getCategoriaId().equals(categoriaId)
        );
        filaItens.sort(Comparator.comparingInt(FilaEsperaItem::getOrdem));

        List<Reserva> reservas = new ArrayList<>();
        for (FilaEsperaItem item : filaItens) {
            Reserva r = LocalStorage.buscarPorId(Reserva.class, item.getReservaId());
            if (r != null) {
                enriquecerReserva(r);
                reservas.add(r);
            }
        }
        return reservas;
    }

    public List<Reserva> listarFilas(long locadoraId) {
        List<FilaEsperaItem> filaItens = LocalStorage.listarTodos(FilaEsperaItem.class);
        List<Reserva> reservas = new ArrayList<>();
        for (FilaEsperaItem item : filaItens) {
            Reserva r = LocalStorage.buscarPorId(Reserva.class, item.getReservaId());
            if (r != null && r.getLocadoraId() != null && r.getLocadoraId().equals(locadoraId)) {
                enriquecerReserva(r);
                reservas.add(r);
            }
        }
        reservas.sort(Comparator
            .comparingLong((Reserva r) -> {
                FilaEsperaItem item = LocalStorage.buscarPrimeiro(FilaEsperaItem.class, f -> f.getReservaId() != null && f.getReservaId().equals(r.getId()));
                return item != null ? item.getCategoriaId() : 0L;
            })
            .thenComparingInt((Reserva r) -> {
                FilaEsperaItem item = LocalStorage.buscarPrimeiro(FilaEsperaItem.class, f -> f.getReservaId() != null && f.getReservaId().equals(r.getId()));
                return item != null ? item.getOrdem() : 0;
            }));
        return reservas;
    }

    public Reserva inserir(Reserva r) {
        return LocalStorage.adicionar(r);
    }

    public void atualizarStatus(long reservaId, StatusReserva status) {
        Reserva r = LocalStorage.buscarPorId(Reserva.class, reservaId);
        if (r != null) {
            r.setStatus(status);
            LocalStorage.atualizar(r);
        }
    }

    public void atualizarVeiculo(long reservaId, long veiculoId) {
        Reserva r = LocalStorage.buscarPorId(Reserva.class, reservaId);
        if (r != null) {
            r.setVeiculoId(veiculoId);
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, veiculoId);
            if (v != null) {
                r.setVeiculoPlaca(v.getPlaca());
                r.setVeiculoModelo(v.getModelo());
                r.setVeiculoImagem(v.getImagem());
            }
            r.setStatus(StatusReserva.CONFIRMADA);
            LocalStorage.atualizar(r);
        }
    }

    public void entrarNaFila(long categoriaId, long reservaId) {
        int proximaOrdem = 1;
        List<FilaEsperaItem> existentes = LocalStorage.buscarTodos(FilaEsperaItem.class, f ->
            f.getCategoriaId() != null && f.getCategoriaId().equals(categoriaId)
        );
        for (FilaEsperaItem item : existentes) {
            if (item.getOrdem() >= proximaOrdem) {
                proximaOrdem = item.getOrdem() + 1;
            }
        }
        FilaEsperaItem item = new FilaEsperaItem();
        item.setCategoriaId(categoriaId);
        item.setReservaId(reservaId);
        item.setOrdem(proximaOrdem);
        item.setEntrouEm(LocalDateTime.now());
        LocalStorage.adicionar(item);
    }

    public void sairDaFila(long reservaId) {
        List<FilaEsperaItem> itens = LocalStorage.buscarTodos(FilaEsperaItem.class, f ->
            f.getReservaId() != null && f.getReservaId().equals(reservaId)
        );
        for (FilaEsperaItem item : itens) {
            LocalStorage.remover(FilaEsperaItem.class, item.getId());
        }
    }

    public void reordenarFila(long categoriaId) {
        List<FilaEsperaItem> itens = LocalStorage.buscarTodos(FilaEsperaItem.class, f ->
            f.getCategoriaId() != null && f.getCategoriaId().equals(categoriaId)
        );
        itens.sort(Comparator.comparingInt(FilaEsperaItem::getOrdem));
        int ordem = 1;
        for (FilaEsperaItem item : itens) {
            item.setOrdem(ordem++);
            LocalStorage.atualizar(item);
        }
    }

    public List<FilaEsperaItem> listarFilaItens(long categoriaId) {
        List<FilaEsperaItem> itens = LocalStorage.buscarTodos(FilaEsperaItem.class, f ->
            f.getCategoriaId() != null && f.getCategoriaId().equals(categoriaId)
        );
        itens.sort(Comparator.comparingInt(FilaEsperaItem::getOrdem));
        return itens;
    }

    public FilaEsperaItem buscarFilaItemPorReservaId(long reservaId) {
        return LocalStorage.buscarPrimeiro(FilaEsperaItem.class, f ->
            f.getReservaId() != null && f.getReservaId().equals(reservaId)
        );
    }

    public Reserva buscarPorId(Long id) {
        Reserva r = LocalStorage.buscarPorId(Reserva.class, id);
        if (r != null) enriquecerReserva(r);
        return r;
    }

    private void enriquecerReservas(List<Reserva> reservas) {
        for (Reserva r : reservas) {
            enriquecerReserva(r);
        }
    }

    private void enriquecerReserva(Reserva r) {
        // Buscar nome do cliente
        Usuario u = LocalStorage.buscarPorId(Usuario.class, r.getClienteId());
        if (u != null) {
            r.setClienteNome(u.getNome());
        }
        // Buscar categoria
        CategoriaVeiculo cat = LocalStorage.buscarPorId(CategoriaVeiculo.class, r.getCategoriaId());
        if (cat != null) {
            r.setCategoriaNome(cat.getNome());
        }
        // Buscar veículo se houver
        if (r.getVeiculoId() != null) {
            Veiculo v = LocalStorage.buscarPorId(Veiculo.class, r.getVeiculoId());
            if (v != null) {
                r.setVeiculoPlaca(v.getPlaca());
                r.setVeiculoModelo(v.getModelo());
                r.setVeiculoImagem(v.getImagem());
            }
        }
    }
}