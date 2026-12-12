package br.edu.ifba.rotaverse.model;

/** Enum de perfis de acesso */
public enum Perfil {
    CLIENTE("Cliente"),
    ATENDENTE("Atendente"),
    GESTAO("Gestão");

    private final String rotulo;

    Perfil(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
