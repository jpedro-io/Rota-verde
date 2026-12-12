package br.edu.ifba.rotaverse.ui.view.gestao;

import br.edu.ifba.rotaverse.model.RankingItem;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** G1 · Gestão da locadora */
public class GestaoView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public GestaoView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        String mes = java.time.LocalDate.now()
                .format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", new Locale("pt", "BR")));
        VBox topo = Layout.topoEscuro("RotaVerde · " + mes, "Gestão da locadora",
                Ui.avatar(user.getIniciais(), 38, false), null);

        HBox linha1 = new HBox(10,
                Componentes.indicador("Utilização da frota", servico.utilizacaoDaFrota() + "%",
                        servico.getVeiculos().stream()
                                .filter(v -> v.getStatus() == br.edu.ifba.rotaverse.model.StatusVeiculo.ALUGADO)
                                .count() + " de " + servico.getVeiculos().size() + " alugados", Ui.INK),
                Componentes.indicador("Aluguéis ativos", String.valueOf(servico.alugueisAtivos()),
                        null, Ui.INK));
        HBox linha2 = new HBox(10,
                Componentes.indicador("Receita do mês", Ui.moedaCurta(servico.receitaDoMes()),
                        servico.totalLocacoes() + " contratos no histórico", Ui.INK),
                Componentes.indicador("Reservas em fila", String.valueOf(servico.totalReservasEmFila()),
                        null, Ui.INK));

        VBox corpo = Layout.corpo(linha1, linha2);
        corpo.setPadding(new Insets(16, 18, 22, 18));

        // Gráfico de locações por categoria
        corpo.getChildren().add(grafico(servico.locacoesPorCategoria()));

        // Ranking de veículos
        corpo.getChildren().add(Componentes.secao("Veículos mais utilizados", "relatório",
                () -> navegador.ir("g2")));
        List<RankingItem> veiculos = servico.identificarVeiculosMaisUtilizados();
        VBox cartaoRanking = Componentes.cartao();
        cartaoRanking.setSpacing(0);
        int posicao = 1;
        for (RankingItem item : veiculos) {
            cartaoRanking.getChildren().add(Componentes.linhaRanking(posicao++, item.getTitulo(),
                    item.getSubtitulo(), item.getQuantidade() + " " + item.getUnidade(),
                    null, item.getImagem()));
            if (posicao <= veiculos.size()) cartaoRanking.getChildren().add(Componentes.divisor());
        }
        if (veiculos.isEmpty()) {
            cartaoRanking.getChildren().add(Ui.texto("Sem locações registradas.", "texto-medio"));
        }
        corpo.getChildren().add(cartaoRanking);

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "g1", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private VBox grafico(Map<String, Long> dados) {
        HBox areaBarras = new HBox(10);
        areaBarras.setAlignment(Pos.BOTTOM_CENTER);
        areaBarras.setPrefHeight(120);
        long maximo = dados.values().stream().mapToLong(Long::longValue).max().orElse(1);

        int indice = 0;
        for (Map.Entry<String, Long> entrada : dados.entrySet()) {
            double proporcao = maximo == 0 ? 0 : (double) entrada.getValue() / maximo;
            Region barra = new Region();
            barra.setPrefWidth(34);
            barra.setMinWidth(34);
            barra.setPrefHeight(Math.max(8, 100 * proporcao));
            barra.setStyle("-fx-background-color: " + (indice == 1 || indice == 2 ? "#B4E0CA" : "#14563D")
                    + "; -fx-background-radius: 5 5 0 0;");
            Label nome = Ui.texto(abreviar(entrada.getKey()), "subtitulo");
            nome.setStyle("-fx-font-size: 9.5px; -fx-text-fill: #7E8C84;");
            VBox coluna = new VBox(6, barra, nome);
            coluna.setAlignment(Pos.BOTTOM_CENTER);
            HBox.setHgrow(coluna, Priority.ALWAYS);
            areaBarras.getChildren().add(coluna);
            indice++;
        }

        String periodo = java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("MMM/yyyy",
                new Locale("pt", "BR")));
        HBox cabecalho = new HBox(Ui.rotulo("Locações por categoria"), Ui.espaco(),
                Ui.texto(periodo, "subtitulo"));
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        VBox cartao = new VBox(12, cabecalho, areaBarras);
        cartao.getStyleClass().add("card");
        return cartao;
    }

    private String abreviar(String nome) {
        return switch (nome) {
            case "Econômico" -> "Econ";
            case "Executivo" -> "Exec";
            default -> nome.length() > 7 ? nome.substring(0, 6) : nome;
        };
    }
}
