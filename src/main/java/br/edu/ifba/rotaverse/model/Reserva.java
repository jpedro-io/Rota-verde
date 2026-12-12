package br.edu.ifba.rotaverse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Entidade reserva */
public class Reserva {
    public static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yy HH'h'mm");

    private Long id;
    private Long locadoraId;
    private Long clienteId;
    private String clienteNome;
    private Long veiculoId;
    private String veiculoPlaca;
    private String veiculoModelo;
    private String veiculoImagem;
    private Long categoriaId;
    private String categoriaNome;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private StatusReserva status = StatusReserva.CONFIRMADA;
    private LocalDateTime ordemSolicitacao = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLocadoraId() { return locadoraId; }
    public void setLocadoraId(Long locadoraId) { this.locadoraId = locadoraId; }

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

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }

    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }

    public LocalDateTime getFim() { return fim; }
    public void setFim(LocalDateTime fim) { this.fim = fim; }

    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }

    public LocalDateTime getOrdemSolicitacao() { return ordemSolicitacao; }
    public void setOrdemSolicitacao(LocalDateTime ordemSolicitacao) { this.ordemSolicitacao = ordemSolicitacao; }

    public String getPeriodoCurto() {
        return inicio.format(DATA_HORA) + " → " + fim.format(DATA_HORA);
    }

    public int getDiarias() {
        long horas = java.time.Duration.between(inicio, fim).toHours();
        return (int) Math.max(1, (horas + 23) / 24);
    }

    public String getCodigo() { return id == null ? "R-—" : "R-" + (1041 + id); }

    @Override
    public String toString() { return getCodigo() + " · " + getPeriodoCurto(); }
}
