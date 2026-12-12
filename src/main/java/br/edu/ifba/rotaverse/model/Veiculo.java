package br.edu.ifba.rotaverse.model;

import java.util.Objects;

/** Entidade veículo (fila de prioridade) */
public class Veiculo implements Comparable<Veiculo> {
    private Long id;
    private Long locadoraId;
    private Long categoriaId;
    private String categoriaNome;
    private String placa;
    private String modelo;
    private int ano;
    private double valorDiaria;
    private StatusVeiculo status = StatusVeiculo.DISPONIVEL;
    private boolean precisaManutencao;
    private Cambio cambio = Cambio.MANUAL;
    private int lugares = 5;
    private int quilometragem;
    private String imagem;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLocadoraId() { return locadoraId; }
    public void setLocadoraId(Long locadoraId) { this.locadoraId = locadoraId; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getCategoriaNome() { return categoriaNome; }
    public void setCategoriaNome(String categoriaNome) { this.categoriaNome = categoriaNome; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }

    public double getValorDiaria() { return valorDiaria; }
    public void setValorDiaria(double valorDiaria) { this.valorDiaria = valorDiaria; }

    public StatusVeiculo getStatus() { return status; }
    public void setStatus(StatusVeiculo status) { this.status = status; }

    public boolean isPrecisaManutencao() { return precisaManutencao; }
    public void setPrecisaManutencao(boolean precisaManutencao) { this.precisaManutencao = precisaManutencao; }

    public Cambio getCambio() { return cambio; }
    public void setCambio(Cambio cambio) { this.cambio = cambio; }

    public int getLugares() { return lugares; }
    public void setLugares(int lugares) { this.lugares = lugares; }

    public int getQuilometragem() { return quilometragem; }
    public void setQuilometragem(int quilometragem) { this.quilometragem = quilometragem; }

    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }

    public boolean isDisponivel() { return status == StatusVeiculo.DISPONIVEL && !precisaManutencao; }

    @Override
    public int compareTo(Veiculo outro) {
        int porDiaria = Double.compare(this.valorDiaria, outro.valorDiaria);
        if (porDiaria != 0) return porDiaria;
        return this.placa.compareTo(outro.placa);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Veiculo)) return false;
        return Objects.equals(id, ((Veiculo) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    public String getDescricaoCurta() {
        return placa + " · " + categoriaNome + " · " + cambio.getRotulo();
    }

    @Override
    public String toString() { return modelo + " (" + placa + ")"; }
}
