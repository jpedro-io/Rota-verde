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
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

/** G2 · Relatórios */
public class RelatoriosView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public RelatoriosView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        VBox topo = Layout.topoEscuro("Consolidado · " + java.time.LocalDate.now().getYear(),
                "Relatórios", null,
                Componentes.icone("download", "Exportar PDF/CSV", () -> exportar(), false));

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(16, 18, 22, 18));

        // Clientes top locadores
        List<RankingItem> clientes = servico.identificarClientesComMaisLocacoes();
        VBox cartaoClientes = Componentes.cartao();
        cartaoClientes.setSpacing(0);
        HBox cabecalhoClientes = new HBox(Ui.rotulo("Clientes top locadores"), Ui.espaco(),
                Ui.texto("12 meses", "subtitulo"));
        cartaoClientes.getChildren().add(cabecalhoClientes);
        cartaoClientes.getChildren().add(Componentes.divisor());
        int posicao = 1;
        for (RankingItem item : clientes) {
            cartaoClientes.getChildren().add(Componentes.linhaRanking(posicao++, item.getTitulo(),
                    item.getSubtitulo(), item.getQuantidade() + " loc.", item.getIniciais(), null));
            if (posicao <= clientes.size()) cartaoClientes.getChildren().add(Componentes.divisor());
        }
        corpo.getChildren().add(cartaoClientes);

        // Situação da frota
        Map<String, Integer> situacao = servico.situacaoDaFrota();
        int disponiveis = situacao.getOrDefault("Disponíveis", 0);
        int alugados = situacao.getOrDefault("Alugados", 0);
        int manutencao = situacao.getOrDefault("Manutenção", 0);
        int total = disponiveis + alugados + manutencao;

        HBox legenda = new HBox(14,
                Componentes.legendaBarra("Disponíveis · " + disponiveis, "#1F8A5F"),
                Componentes.legendaBarra("Alugados · " + alugados, "#07271D"),
                Componentes.legendaBarra("Manutenção · " + manutencao, "#7E8C84"));
        legenda.setAlignment(Pos.CENTER_LEFT);

        HBox cabecalhoFrota = new HBox(Ui.rotulo("Situação da frota agora"), Ui.espaco(),
                Ui.texto(total + " veículos", "subtitulo"));
        cabecalhoFrota.setAlignment(Pos.CENTER_LEFT);

        VBox cartaoFrota = new VBox(12, cabecalhoFrota,
                Componentes.barraSituacao(disponiveis, alugados, manutencao), legenda);
        cartaoFrota.getStyleClass().add("card");
        corpo.getChildren().add(cartaoFrota);

        Node nota = Componentes.nota("Exportação em PDF/CSV dos relatórios de frota e do ranking de clientes "
                + "top locadores.");
        corpo.getChildren().add(nota);

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "g2", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private void exportar() {
        javafx.scene.control.Alert alerta = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION,
                "Relatórios gerados em memória a partir das consultas SQL de ranking "
                        + "(identificarClientesComMaisLocacoes e identificarVeiculosMaisUtilizados).\n\n"
                        + "Nesta versão acadêmica a exportação é ilustrativa.");
        alerta.setHeaderText("Exportação");
        alerta.showAndWait();
    }
}
