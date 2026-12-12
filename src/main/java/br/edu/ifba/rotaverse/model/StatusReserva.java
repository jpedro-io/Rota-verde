package br.edu.ifba.rotaverse.model;

/** Enum de status da reserva */
public enum StatusReserva {
    CONFIRMADA("Confirmada"),
    ESPERA("Na fila"),
    CANCELADA("Cancelada"),
    FINALIZADA("Finalizada");

    private final String rotulo;

    StatusReserva(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
