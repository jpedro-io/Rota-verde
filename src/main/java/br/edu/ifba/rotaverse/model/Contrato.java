package br.edu.ifba.rotaverse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Entidade contrato de aluguel */
public class Contrato {
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yy");

    private Long id;
    private Long reservaId;
    private Long clienteId;
    private String clienteNome;
    private Long veiculoId;
    private String veiculoPlaca;
    private String veiculoModelo;
    private String veiculoImagem;
    private LocalDateTime momentoRetirada;
    private LocalDateTime momentoDevolucao;
    private double tarifaDiaria;
    private Double valorTotal;
    private Integer quilometragemDevolucao;
    private String combustivelDevolucao;
    private boolean avaria;
    private double franquiaAvaria;
    private String checklistSaida;
    private String observacao;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservaId() { return reservaId; }
    public void setReservaId(Long reservaId) { this.reservaId = reservaId; }

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }

    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }

    public Long getVeiculoId() { return veiculoId; }
    public void setVeiculoId(Long veiculoId) { this.veiculoId = veiculoId; }

    public String getVeiculoPlaca() { return veiculoPlaca; }
    public void setVeiculoPlaca(String veiculoPlaca) { this.veiculoPlaca = veiculoPlaca; }

    public String getVeiculoModelo() { return veiculoModelo; }
    public void setVeiculoModelo(String veiculoModelo) { this.veiculoModelo = veiculoModelo; }

    public String getVeiculoImagem() { return veiculoImagem; }
    public void setVeiculoImagem(String veiculoImagem) { this.veiculoImagem = veiculoImagem; }

    public LocalDateTime getMomentoRetirada() { return momentoRetirada; }
    public void setMomentoRetirada(LocalDateTime momentoRetirada) { this.momentoRetirada = momentoRetirada; }

    public LocalDateTime getMomentoDevolucao() { return momentoDevolucao; }
    public void setMomentoDevolucao(LocalDateTime momentoDevolucao) { this.momentoDevolucao = momentoDevolucao; }

    public double getTarifaDiaria() { return tarifaDiaria; }
    public void setTarifaDiaria(double tarifaDiaria) { this.tarifaDiaria = tarifaDiaria; }

    public Double getValorTotal() { return valorTotal; }
    public void setValorTotal(Double valorTotal) { this.valorTotal = valorTotal; }

    public Integer getQuilometragemDevolucao() { return quilometragemDevolucao; }
    public void setQuilometragemDevolucao(Integer quilometragemDevolucao) { this.quilometragemDevolucao = quilometragemDevolucao; }

    public String getCombustivelDevolucao() { return combustivelDevolucao; }
    public void setCombustivelDevolucao(String combustivelDevolucao) { this.combustivelDevolucao = combustivelDevolucao; }

    public boolean isAvaria() { return avaria; }
    public void setAvaria(boolean avaria) { this.avaria = avaria; }

    public double getFranquiaAvaria() { return franquiaAvaria; }
    public void setFranquiaAvaria(double franquiaAvaria) { this.franquiaAvaria = franquiaAvaria; }

    public String getChecklistSaida() { return checklistSaida; }
    public void setChecklistSaida(String checklistSaida) { this.checklistSaida = checklistSaida; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public boolean isFinalizado() { return momentoDevolucao != null; }

    public String getPeriodoLegenda() {
        if (momentoRetirada == null) return "";
        if (momentoDevolucao == null) return momentoRetirada.format(DIA) + " → em curso";
        return momentoRetirada.format(DIA) + " → " + momentoDevolucao.format(DIA) + " · " + getDiarias() + " dias";
    }

    public int getDiarias() {
        if (momentoRetirada == null || momentoDevolucao == null) return 0;
        long horas = java.time.Duration.between(momentoRetirada, momentoDevolucao).toHours();
        return (int) Math.max(1, (horas + 23) / 24);
    }

    public String getCodigo() { return id == null ? "C-—" : "C-" + (2100 + id); }
}
