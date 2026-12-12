package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Veiculo;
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
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** C3 · Disponíveis no período */
public class DisponiveisView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;
    private String ordenacao = "Menor diária";

    public DisponiveisView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        String periodo = Ui.dataHora(contexto.getInicio()) + " → " + Ui.dataHora(contexto.getFim())
                + " · " + Ui.plural(contexto.getDiarias(), "diária", "diárias");

        HBox topo = Layout.topoVoltar("Disponíveis no período", periodo, navegador::voltar,
                Componentes.icone("filtro", "Filtros", () -> {
                }, true));

        List<Veiculo> lista = new ArrayList<>(servico.disponiveisNoPeriodo(
                contexto.getCategoriaFiltro(), contexto.getInicio(), contexto.getFim()));

        VBox conteudo = new VBox(12);
        VBox resultados = new VBox(10);
        conteudo.getChildren().add(resultados);

        HBox segmentado = Componentes.segmentado(List.of("Menor diária", "Categoria", "Câmbio"), 0, indice -> {
            ordenacao = switch (indice) {
                case 1 -> "Categoria";
                case 2 -> "Câmbio";
                default -> "Menor diária";
            };
            montarLista(resultados, lista, periodo);
        });

        montarLista(resultados, lista, periodo);

        VBox corpo = Layout.corpo(segmentado, conteudo);
        String categoria = contexto.getCategoriaFiltro() == null ? null
                : servico.buscarCategoria(contexto.getCategoriaFiltro()).getNome();
        if (categoria != null) {
            corpo.getChildren().add(1, Componentes.nota("Filtrando por categoria: " + categoria
                    + " · a lista segue a fila de prioridade (menor diária, empate pela placa)."));
        }

        VBox raiz = new VBox(topo, Layout.rolagem(corpo),
                Layout.navInferior(navegador.usuario(), "c2", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private void montarLista(VBox destino, List<Veiculo> original, String periodo) {
        List<Veiculo> lista = new ArrayList<>(original);
        switch (ordenacao) {
            case "Categoria" -> lista.sort(Comparator.comparing(Veiculo::getCategoriaNome)
                    .thenComparing(Veiculo::getValorDiaria));
            case "Câmbio" -> lista.sort(Comparator.comparing((Veiculo v) -> v.getCambio().name())
                    .thenComparing(Veiculo::getValorDiaria));
            default -> lista.sort(Comparator.naturalOrder());
        }
        destino.getChildren().clear();
        if (lista.isEmpty()) {
            destino.getChildren().add(Componentes.alerta(
                    "Nenhum veículo livre neste período. Solicite por categoria: você entra na fila "
                            + "FIFO e é avisado quando um veículo for devolvido."));
            destino.getChildren().add(Componentes.primario("Entrar na fila por categoria", "relogio",
                    () -> navegador.ir("c5")));
            return;
        }
        for (Veiculo v : lista) {
            HBox linhaPreco = new HBox(4, Ui.texto("R$ " + (int) v.getValorDiaria(), "forte"),
                    Ui.texto("/dia", "subtitulo"));
            linhaPreco.setAlignment(Pos.BASELINE_LEFT);
            VBox direita = new VBox(6, Componentes.badge("Disponível", "badge-verde"), linhaPreco);
            direita.setAlignment(Pos.CENTER_RIGHT);
            destino.getChildren().add(Componentes.linhaVeiculo(v, direita, () -> {
                contexto.setVeiculoSelecionado(v);
                navegador.ir("c4");
            }));
        }
        Label legenda = Ui.texto("Conflito de período verificado para " + periodo, "subtitulo");
        legenda.setPadding(new Insets(4, 0, 0, 2));
        destino.getChildren().add(legenda);
    }
}
