package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** C5 · Nova reserva */
public class NovaReservaView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;
    private boolean porCategoria = false;
    private final Label mensagem = Ui.texto("", "subtitulo");

    public NovaReservaView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Veiculo veiculo = contexto.getVeiculoSelecionado();
        if (veiculo == null && !servico.getVeiculos().isEmpty()) {
            veiculo = servico.getVeiculos().get(0);
            contexto.setVeiculoSelecionado(veiculo);
        }
        final Veiculo escolhido = veiculo;

        HBox topo = Layout.topoVoltar("Nova reserva", "Revise antes de confirmar", navegador::voltar, null);

        var cliente = servico.buscarClientePorId(navegador.usuario().getId());
        String clienteTexto = cliente == null ? navegador.usuario().getNome()
                : cliente.getNome() + " · CPF " + cliente.getDocumentoMascarado();

        VBox resumo = Componentes.cartao(
                Componentes.linhaValor("Período", Ui.dataHora(contexto.getInicio()) + " → "
                        + Ui.dataHora(contexto.getFim()), true),
                Componentes.linhaValor("Retirada e devolução", "Loja Centro", true),
                Componentes.linhaValor("Cliente", clienteTexto, true));

        // Opção 1: veículo específico
        VBox opcaoVeiculo = new VBox(3,
                Ui.texto("Veículo específico", "forte"),
                Ui.texto(escolhido == null ? "—"
                        : escolhido.getPlaca() + " · " + escolhido.getModelo()
                          + " · " + Ui.moeda(escolhido.getValorDiaria()) + "/dia", "subtitulo"));
        VBox opcaoCategoria = new VBox(3,
                Ui.texto("Por categoria", "forte"),
                Ui.texto(escolhido == null ? "Qualquer veículo disponível no período"
                        : "Qualquer " + escolhido.getCategoriaNome() + " disponível no período", "subtitulo"));

        final VBox[] opcoes = new VBox[2];
        StackPane radioA = radio(true);
        StackPane radioB = radio(false);
        HBox linhaA = new HBox(10, radioA, opcaoVeiculo);
        HBox linhaB = new HBox(10, radioB, opcaoCategoria);
        linhaA.setAlignment(Pos.CENTER_LEFT);
        linhaB.setAlignment(Pos.CENTER_LEFT);
        opcoes[0] = estiloSelecao(linhaA, true);
        opcoes[1] = estiloSelecao(linhaB, false);

        Runnable atualizarSelecao = () -> {
            radioA.getChildren().setAll(bolinha(!porCategoria));
            radioB.getChildren().setAll(bolinha(porCategoria));
            opcoes[0].getStyleClass().remove("selecionado");
            opcoes[1].getStyleClass().remove("selecionado");
            if (porCategoria) opcoes[1].getStyleClass().add("selecionado");
            else opcoes[0].getStyleClass().add("selecionado");
        };
        opcoes[0].setOnMouseClicked(e -> { porCategoria = false; atualizarSelecao.run(); });
        opcoes[1].setOnMouseClicked(e -> { porCategoria = true; atualizarSelecao.run(); });

        Node nota = Componentes.nota("Na reserva por categoria, o sistema associa automaticamente o veículo "
                + "de menor diária disponível — desempate por placa. Sem veículo livre, a solicitação entra na "
                + "fila FIFO.");

        int diarias = contexto.getDiarias();
        double tarifa = escolhido == null ? 0 : escolhido.getValorDiaria();
        VBox valores = Componentes.cartao(
                Componentes.linhaValor(diarias + " diárias x " + Ui.moeda(tarifa),
                        Ui.moeda(diarias * tarifa), true),
                Componentes.linhaValor("Proteção básica", Ui.moeda(LocadoraService.PROTECAO_BASICA), true),
                Componentes.divisor(),
                Componentes.linhaValor("Total a pagar na retirada",
                        Ui.moeda(LocadoraService.estimativa(diarias, tarifa)), true));

        mensagem.setStyle("-fx-text-fill: #B4232A; -fx-font-size: 12px;");
        mensagem.setVisible(false);
        mensagem.setManaged(false);

        var confirmar = Componentes.primario("Confirmar reserva", "check", () -> {
            try {
                Reserva r;
                if (porCategoria) {
                    r = servico.solicitarReservaPorCategoria(navegador.usuario().getId(),
                            escolhido.getCategoriaId(), contexto.getInicio(), contexto.getFim());
                } else {
                    r = servico.solicitarReservaPorVeiculo(navegador.usuario().getId(),
                            escolhido.getId(), contexto.getInicio(), contexto.getFim());
                }
                contexto.setReservaSelecionada(r);
                navegador.ir(r.getStatus() == StatusReserva.ESPERA ? "c7" : "c6");
            } catch (RuntimeException ex) {
                mensagem.setText(ex.getMessage());
                mensagem.setVisible(true);
                mensagem.setManaged(true);
            }
        });

        Label rodape = Ui.texto("Cancelamento gratuito até o momento da retirada", "subtitulo");
        rodape.setAlignment(Pos.CENTER);
        rodape.setMaxWidth(Double.MAX_VALUE);

        VBox corpo = Layout.corpo(resumo,
                Componentes.secao("Como quer reservar?", null, null),
                opcoes[0], opcoes[1], nota, valores, mensagem);
        corpo.setPadding(new Insets(14, 18, 12, 18));

        VBox barra = new VBox(8, confirmar, rodape);
        barra.setPadding(new Insets(10, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private VBox estiloSelecao(HBox conteudo, boolean selecionado) {
        VBox caixa = new VBox(conteudo);
        caixa.getStyleClass().add("selecionavel");
        if (selecionado) caixa.getStyleClass().add("selecionado");
        caixa.setPadding(new Insets(12));
        return caixa;
    }

    private StackPane radio(boolean marcado) {
        StackPane caixa = new StackPane(bolinha(marcado));
        caixa.setMinSize(20, 20);
        caixa.setPrefSize(20, 20);
        caixa.setMaxSize(20, 20);
        caixa.setStyle("-fx-background-radius: 50; -fx-border-color: #14563D; -fx-border-radius: 50;"
                + " -fx-border-width: 1.5;");
        return caixa;
    }

    private Node bolinha(boolean marcado) {
        javafx.scene.shape.Circle circulo = new javafx.scene.shape.Circle(5);
        circulo.setFill(marcado ? Ui.VERDE_700 : javafx.scene.paint.Color.TRANSPARENT);
        return circulo;
    }
}
