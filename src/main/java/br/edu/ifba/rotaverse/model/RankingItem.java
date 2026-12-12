package br.edu.ifba.rotaverse.model;

/** Linha de ranking dos relatórios */
public class RankingItem {
    private final String titulo;
    private final String subtitulo;
    private final long quantidade;
    private final String unidade;
    private final String imagem;
    private final String iniciais;

    public RankingItem(String titulo, String subtitulo, long quantidade, String unidade, String imagem, String iniciais) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.quantidade = quantidade;
        this.unidade = unidade;
        this.imagem = imagem;
        this.iniciais = iniciais;
    }

    public String getTitulo() { return titulo; }
    public String getSubtitulo() { return subtitulo; }
    public long getQuantidade() { return quantidade; }
    public String getUnidade() { return unidade; }
    public String getImagem() { return imagem; }
    public String getIniciais() { return iniciais; }
}
