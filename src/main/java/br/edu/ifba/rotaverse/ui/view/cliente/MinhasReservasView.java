package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** C8 · Minhas reservas */
public class MinhasReservasView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public MinhasReservasView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        var cliente = servico.buscarClientePorId(user.getId());
        long locacoes = servico.contarLocacoesDoCliente(user.getId());

        Node avatar = Ui.avatar(user.getIniciais(), 38, true);
        VBox topo = Layout.topoEscuro((cliente == null ? user.getNome() : cliente.getNome())
                + " · " + Ui.plural(locacoes, "locação", "locações"), "Minhas reservas", avatar, null);

        List<Reserva> ativas = servico.reservasDoCliente(user.getId());
        long totalHistorico = servico.historicoDoCliente(user.getId()).size();

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(0, 18, 22, 18));

        HBox segmentado = Componentes.segmentado(
                List.of("Ativas (" + ativas.size() + ")", "Histórico (" + totalHistorico + ")"), 0, indice -> {
                    if (indice == 1) {
                        navegador.ir("c9");
                    }
                });
        corpo.getChildren().add(segmentado);

        if (ativas.isEmpty()) {
            corpo.getChildren().add(Componentes.cartao(
                    Ui.texto("Nenhuma reserva ativa", "forte"),
                    Ui.texto("Faça uma busca por período na tela inicial para reservar.", "subtitulo"),
                    Componentes.primario("Buscar veículos", "busca", () -> navegador.ir("c2"))));
        }

        for (Reserva r : ativas) {
            String legenda = r.getPeriodoCurto();
            if (r.getStatus() == StatusReserva.ESPERA) {
                int posicao = servico.consultarPosicaoNaFila(r.getId());
                int total = servico.tamanhoDaFila(r.getCategoriaId());
                legenda += " · posição " + posicao + " de " + total;
            }
            Node foto = Ui.foto(r.getVeiculoImagem(), 76, 50);
            VBox textos = new VBox(2,
                    Ui.texto(tituloReserva(r), "forte"),
                    Ui.texto(legenda, "subtitulo"));
            HBox.setHgrow(textos, Priority.ALWAYS);
            HBox linhaTopo = new HBox(12, foto, textos, Componentes.badgeReserva(r.getStatus()));
            linhaTopo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            HBox acoes = new HBox(10);
            if (r.getStatus() == StatusReserva.ESPERA) {
                var verFila = Componentes.secundario("Ver posição na fila", () -> {
                    contexto.setReservaSelecionada(r);
                    navegador.ir("c7");
                });
                acoes.getChildren().add(verFila);
            } else {
                var detalhes = Componentes.secundario("Detalhes", () -> {
                    contexto.setReservaSelecionada(r);
                    navegador.ir("c6");
                });
                acoes.getChildren().add(detalhes);
            }
            var cancelar = Componentes.perigo("Cancelar", () -> confirmarCancelamento(r));
            acoes.getChildren().add(cancelar);
            for (Node n : acoes.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

            VBox cartao = new VBox(12, linhaTopo, acoes);
            cartao.getStyleClass().add("card");
            corpo.getChildren().add(cartao);
        }

        corpo.getChildren().add(Ui.texto("Cancelamento permitido apenas antes da retirada do veículo.", "subtitulo"));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "c8", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private String tituloReserva(Reserva r) {
        String nome = r.getVeiculoModelo() == null ? r.getCategoriaNome() + " por categoria" : r.getVeiculoModelo();
        return nome + " · " + r.getCodigo();
    }

    private void confirmarCancelamento(Reserva r) {
        javafx.scene.control.Dialog<Boolean> dialogo = new javafx.scene.control.Dialog<>();
        dialogo.setTitle("Cancelar reserva");
        VBox conteudo = new VBox(12,
                Ui.texto("Cancelar a reserva " + r.getCodigo() + "?", "titulo-tela"),
                Ui.texto("O " + (r.getVeiculoModelo() == null ? r.getCategoriaNome() : r.getVeiculoModelo())
                        + " " + (r.getVeiculoPlaca() == null ? "" : r.getVeiculoPlaca() + " ")
                        + "será liberado imediatamente e a próxima pessoa da fila de espera será promovida.",
                        "texto-medio"));
        HBox botoes = new HBox(10);
        var sim = Componentes.perigo("Sim, cancelar", null);
        var nao = Componentes.secundario("Manter reserva", null);
        sim.setOnAction(e -> {
            dialogo.setResult(true);
            dialogo.close();
        });
        nao.setOnAction(e -> {
            dialogo.setResult(false);
            dialogo.close();
        });
        botoes.getChildren().addAll(sim, nao);
        for (Node n : botoes.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        conteudo.getChildren().add(botoes);
        conteudo.setPadding(new Insets(16));
        conteudo.setPrefWidth(340);

        dialogo.getDialogPane().setContent(conteudo);
        dialogo.getDialogPane().getButtonTypes().add(javafx.scene.control.ButtonType.CLOSE);
        var resultado = dialogo.showAndWait();
        if (resultado.isPresent() && resultado.get()) {
            try {
                var efeito = servico.cancelarReserva(r.getId());
                contexto.setReservaSelecionada(null);
                notificar(efeito.getMensagem());
                navegador.ir("c8");
            } catch (RuntimeException ex) {
                notificar("Não foi possível cancelar: " + ex.getMessage());
            }
        }
    }

    private void notificar(String mensagem) {
        javafx.scene.control.Alert alerta = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION, mensagem);
        alerta.setHeaderText("Reserva atualizada");
        alerta.showAndWait();
    }
}
