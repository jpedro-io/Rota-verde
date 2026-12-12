package br.edu.ifba.rotaverse.model;

/** Enum de status do veículo */
public enum StatusVeiculo {
    DISPONIVEL("Disponível"),
    ALUGADO("Alugado"),
    MANUTENCAO("Manutenção");

    private final String rotulo;

    StatusVeiculo(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
