package br.edu.ifba.rotaverse.model;

/** Entidade categoria de veículo */
public class CategoriaVeiculo {
    private Long id;
    private Long locadoraId;
    private String nome;
    private double tarifaBase;

    public CategoriaVeiculo() { }

    public CategoriaVeiculo(Long locadoraId, String nome, double tarifaBase) {
        this.locadoraId = locadoraId;
        this.nome = nome;
        this.tarifaBase = tarifaBase;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLocadoraId() { return locadoraId; }
    public void setLocadoraId(Long locadoraId) { this.locadoraId = locadoraId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getTarifaBase() { return tarifaBase; }
    public void setTarifaBase(double tarifaBase) { this.tarifaBase = tarifaBase; }

    @Override
    public String toString() { return nome; }
}
