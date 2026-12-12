package br.edu.ifba.rotaverse.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Entidade cliente (lista dinâmica) */
public class Cliente {
    private Long id;
    private Long locadoraId;
    private String nome;
    private String documento;
    private String telefone;
    private String email;
    private LocalDate clienteDesde;

    public Cliente() { }

    public Cliente(String nome, String documento, String telefone, String email) {
        this.nome = nome;
        this.documento = documento;
        this.telefone = telefone;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLocadoraId() { return locadoraId; }
    public void setLocadoraId(Long locadoraId) { this.locadoraId = locadoraId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getClienteDesde() { return clienteDesde; }
    public void setClienteDesde(LocalDate clienteDesde) { this.clienteDesde = clienteDesde; }

    public String getIniciais() {
        if (nome == null || nome.isBlank()) return "?";
        String[] partes = nome.trim().split("\\s+");
        if (partes.length == 1) return partes[0].substring(0, 1).toUpperCase();
        return (partes[0].substring(0, 1) + partes[partes.length - 1].substring(0, 1)).toUpperCase();
    }

    public String getDocumentoMascarado() {
        if (documento == null || documento.length() < 4) return documento;
        return "•••" + documento.substring(documento.length() - 6);
    }

    public String getPrimeiroNome() {
        if (nome == null || nome.isBlank()) return "";
        return nome.trim().split("\\s+")[0];
    }

    @Override
    public String toString() { return nome; }

    public static LocalDateTime agora() { return LocalDateTime.now(); }
}
