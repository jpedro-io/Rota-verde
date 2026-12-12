package br.edu.ifba.rotaverse.ui;

/** Contrato de navegação */
public interface Navegador {
    void ir(String rota);

    void voltar();

    void sair();

    br.edu.ifba.rotaverse.model.Usuario usuario();
}
