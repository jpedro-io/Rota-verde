package br.edu.ifba.rotaverse.ui.view.atendente;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** A4 · Cancelamentos no balcão */
public class CancelamentosView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public CancelamentosView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        HBox topo = Layout.topoVoltar("Cancelamentos", "Reservas antes da retirada · balcão",
                navegador::voltar, null);

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(14, 18, 22, 18));
        corpo.getChildren().add(Componentes.alerta("O cancelamento libera o veículo imediatamente e promove "
                + "automaticamente o primeiro cliente da fila da categoria. Reservas já retiradas não podem ser "
                + "canceladas."));

        List<Reserva> ativas = servico.getReservasAtivas();
        if (ativas.isEmpty()) {
            corpo.getChildren().add(Componentes.cartao(Ui.texto("Nenhuma reserva ativa.", "texto-medio")));
        }

        for (Reserva r : ativas) {
            Node foto = Ui.foto(r.getVeiculoImagem(), 84, 52);
            String titulo = (r.getVeiculoModelo() == null ? r.getCategoriaNome() + " por categoria" : r.getVeiculoModelo())
                    + " · " + r.getCodigo();
            VBox textos = new VBox(2,
                    Ui.texto(titulo, "forte"),
                    Ui.texto(r.getClienteNome() + " · " + r.getPeriodoCurto(), "subtitulo"));
            HBox.setHgrow(textos, Priority.ALWAYS);
            HBox linhaTopo = new HBox(12, foto, textos, Componentes.badgeReserva(r.getStatus()));
            linhaTopo.setAlignment(Pos.CENTER_LEFT);

            var cancelar = Componentes.perigo("Cancelar e liberar veículo", () -> {
                try {
                    var efeito = servico.cancelarReserva(r.getId());
                    StringBuilder detalhe = new StringBuilder(efeito.getMensagem());
                    if (efeito.getPromovida() != null) {
                        detalhe.append("\n\nPromovida: ").append(efeito.getPromovida().getClienteNome())
                                .append(" · ").append(efeito.getPromovida().getCodigo())
                                .append(" recebeu o veículo ")
                                .append(efeito.getPromovida().getVeiculoPlaca() == null ? ""
                                        : efeito.getPromovida().getVeiculoPlaca());
                    } else {
                        detalhe.append("\n\nNinguém foi promovido: não havia veículo livre para a categoria.");
                    }
                    RetiradaView.Alerta.info("Cancelamento registrado", detalhe.toString());
                    navegador.ir("a4");
                } catch (RuntimeException ex) {
                    RetiradaView.Alerta.erro("Cancelamento recusado", ex.getMessage());
                }
            });

            VBox cartao = new VBox(12, linhaTopo, cancelar);
            cartao.getStyleClass().add("card");
            corpo.getChildren().add(cartao);
        }

        corpo.getChildren().add(Componentes.nota("Esta tela executa o mesmo cancelarReserva usado pelo cliente — "
                + "a diferença é que aqui o atendente vê a promoção da fila acontecer."));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo),
                Layout.navInferior(navegador.usuario(), "a2", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }
}
