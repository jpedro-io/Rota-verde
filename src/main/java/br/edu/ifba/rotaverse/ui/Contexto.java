package br.edu.ifba.rotaverse.ui;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.Veiculo;
import br.edu.ifba.rotaverse.service.LocadoraService;

import java.time.LocalDateTime;

/** Estado compartilhado entre as telas */
public class Contexto {
    private LocalDateTime inicio = LocadoraService.inicioPadrao();
    private LocalDateTime fim = LocadoraService.fimPadrao(4);
    private Long categoriaFiltro;
    private Veiculo veiculoSelecionado;
    private Reserva reservaSelecionada;
    private Contrato contratoSelecionado;
    private String filtroFrota = "Todos";
    private String ordenacao = "Menor diária";

    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }

    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }

    public Long getCategoriaFiltro() { return categoriaFiltro; }
    public void setCategoriaFiltro(Long categoriaFiltro) { this.categoriaFiltro = categoriaFiltro; }

    public Veiculo getVeiculoSelecionado() { return veiculoSelecionado; }
    public void setVeiculoSelecionado(Veiculo veiculoSelecionado) { this.veiculoSelecionado = veiculoSelecionado; }

    public Reserva getReservaSelecionada() { return reservaSelecionada; }
    public void setReservaSelecionada(Reserva reservaSelecionada) { this.reservaSelecionada = reservaSelecionada; }

    public Contrato getContratoSelecionado() { return contratoSelecionado; }
    public void setContratoSelecionado(Contrato contratoSelecionado) { this.contratoSelecionado = contratoSelecionado; }

    public String getFiltroFrota() { return filtroFrota; }
    public void setFiltroFrota(String filtroFrota) { this.filtroFrota = filtroFrota; }

    public String getOrdenacao() { return ordenacao; }
    public void setOrdenacao(String ordenacao) { this.ordenacao = ordenacao; }

    public int getDiarias() {
        return LocadoraService.calcularDiarias(inicio, fim);
    }
}
