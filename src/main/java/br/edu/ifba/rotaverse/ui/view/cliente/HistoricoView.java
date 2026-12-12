package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** C9 · Histórico de locações */
public class HistoricoView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public HistoricoView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        var cliente = servico.buscarClientePorId(user.getId());
        List<Contrato> contratos = servico.historicoDoCliente(user.getId());

        String desde = cliente == null || cliente.getClienteDesde() == null ? ""
                : " · cliente desde " + cliente.getClienteDesde().getYear();
        HBox topo = Layout.topoVoltar("Histórico de locações",
                contratos.size() + " contratos" + desde, navegador::voltar,
                Componentes.icone("download", "Exportar", () -> {
                }, true));

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(14, 18, 22, 18));

        if (contratos.isEmpty()) {
            corpo.getChildren().add(Componentes.cartao(
                    Ui.texto("Nenhum contrato finalizado ainda.", "forte"),
                    Ui.texto("Seus aluguéis aparecem aqui depois da devolução.", "subtitulo")));
        }

        for (Contrato ct : contratos) {
            Label valor = Ui.texto(Ui.moeda(ct.getValorTotal() == null ? 0 : ct.getValorTotal()), "forte");
            valor.setWrapText(false);
            valor.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            VBox direita = new VBox(6, valor, Componentes.badge("Finalizado", "badge-neutro"));
            direita.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            direita.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
            HBox linha = Componentes.linhaContrato(ct, direita);
            linha.setOnMouseClicked(e -> {
                contexto.setContratoSelecionado(ct);
                navegador.ir("perfil");
            });
            corpo.getChildren().add(linha);
        }

        corpo.getChildren().add(Componentes.nota("Histórico completo mantido em lista dinâmica — contratos atuais "
                + "e anteriores sempre consultáveis."));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "c9", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }
}
