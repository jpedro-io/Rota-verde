package br.edu.ifba.rotaverse.model;

/** Enum de câmbio */
public enum Cambio {
    MANUAL("manual"),
    AUTOMATICO("automático");

    private final String rotulo;

    Cambio(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
