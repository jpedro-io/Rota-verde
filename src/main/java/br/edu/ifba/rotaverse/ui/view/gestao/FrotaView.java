package br.edu.ifba.rotaverse.ui.view.gestao;

import br.edu.ifba.rotaverse.model.StatusVeiculo;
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
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** G3 · Frota */
public class FrotaView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;
    private String filtro = "Todos";

    public FrotaView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
        this.filtro = contexto.getFiltroFrota();
    }

    public Node criar() {
        var user = navegador.usuario();
        VBox topo = Layout.topoEscuro(servico.getVeiculos().size() + " veículos · Loja Centro", "Frota",
                null, Componentes.icone("mais", "Cadastrar veículo", () -> navegador.ir("g4"), false));

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(14, 18, 22, 18));

        VBox lista = new VBox(10);
        HBox chips = Componentes.chipsFixos(List.of("Todos", "Livres", "Alugados", "Oficina"), filtro, escolha -> {
            filtro = escolha;
            contexto.setFiltroFrota(escolha);
            montarLista(lista);
        });
        montarLista(lista);
        corpo.getChildren().addAll(chips, lista);
        corpo.getChildren().add(Componentes.nota("Toque em um veículo para alterar o status ou marcar necessidade "
                + "de manutenção — ele sai da fila de disponibilidade na hora."));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "g3", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private void montarLista(VBox destino) {
        destino.getChildren().clear();
        List<Veiculo> veiculos = new ArrayList<>(servico.getVeiculos());
        switch (filtro) {
            case "Livres" -> veiculos.removeIf(v -> v.getStatus() != StatusVeiculo.DISPONIVEL);
            case "Alugados" -> veiculos.removeIf(v -> v.getStatus() != StatusVeiculo.ALUGADO);
            case "Oficina" -> veiculos.removeIf(v -> v.getStatus() != StatusVeiculo.MANUTENCAO);
            default -> { }
        }
        if (veiculos.isEmpty()) {
            destino.getChildren().add(Componentes.cartao(Ui.texto("Nenhum veículo neste filtro.", "texto-medio")));
            return;
        }
        for (Veiculo v : veiculos) {
            long locacoes = servico.contarUtilizacoesDoVeiculo(v.getId());
            String legenda;
            if (v.getStatus() == StatusVeiculo.ALUGADO) {
                String quando = servico.getReservasAtivas().stream()
                        .filter(r -> v.getId().equals(r.getVeiculoId()))
                        .map(r -> "devolve " + Ui.data(r.getFim()))
                        .findFirst().orElse("em locação");
                legenda = quando;
            } else if (v.getStatus() == StatusVeiculo.MANUTENCAO) {
                legenda = "avaria na porta D";
            } else {
                String reservado = servico.getReservasAtivas().stream()
                        .filter(r -> v.getId().equals(r.getVeiculoId()))
                        .map(r -> "reservado " + Ui.data(r.getInicio()))
                        .findFirst().orElse("livre para associar");
                legenda = reservado;
            }

            Label linha2 = Ui.texto(v.getPlaca() + " · " + v.getCategoriaNome() + " · R$ "
                    + (int) v.getValorDiaria() + "/dia", "subtitulo");
            linha2.setWrapText(false);
            Label linha3 = Ui.texto(locacoes + " locações · " + legenda, "subtitulo");
            linha3.setWrapText(false);
            VBox textos = new VBox(2, Ui.texto(v.getModelo(), "forte"), linha2, linha3);
            HBox.setHgrow(textos, Priority.ALWAYS);
            Node foto = Ui.foto(v.getImagem(), 84, 52);
            HBox linha = new HBox(12, foto, textos, Componentes.badgeVeiculo(v.getStatus()));
            linha.setAlignment(Pos.CENTER_LEFT);
            VBox cartao = new VBox(linha);
            cartao.getStyleClass().addAll("card", "hover-card");
            cartao.setPadding(new Insets(10, 12, 10, 10));
            cartao.setStyle("-fx-cursor: hand;");
            cartao.setOnMouseClicked(e -> abrirAcoes(v, cartao));
            destino.getChildren().add(cartao);
        }
    }

    private void abrirAcoes(Veiculo v, Node ancora) {
        ContextMenu menu = new ContextMenu();
        MenuItem manutencao = new MenuItem("Marcar necessidade de manutenção (sai da fila)");
        manutencao.setOnAction(e -> {
            servico.definirNecessidadeManutencao(v.getId(), true);
            navegador.ir("g3");
        });
        MenuItem liberar = new MenuItem("Liberar veículo (volta a disponível)");
        liberar.setOnAction(e -> {
            servico.definirNecessidadeManutencao(v.getId(), false);
            navegador.ir("g3");
        });
        MenuItem alugado = new MenuItem("Marcar como alugado");
        alugado.setOnAction(e -> {
            servico.alterarStatusVeiculo(v.getId(), StatusVeiculo.ALUGADO);
            navegador.ir("g3");
        });
        menu.getItems().addAll(manutencao, liberar, alugado);
        menu.show(ancora, javafx.geometry.Side.BOTTOM, 10, 0);
    }
}
