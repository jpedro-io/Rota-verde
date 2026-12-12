package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Icone;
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
import javafx.scene.paint.Color;

/** C6 · Reserva confirmada */
public class ReservaConfirmadaView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public ReservaConfirmadaView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Reserva r = contexto.getReservaSelecionada();
        if (r == null) {
            HBox topo = Layout.topoVoltar("Reserva", null, navegador::voltar, null);
            return new VBox(topo, Layout.rolagem(Layout.corpo(
                    Ui.texto("Nenhuma reserva selecionada.", "texto"))));
        }

        HBox topo = Layout.topoVoltar("Reserva", r.getCodigo() + " · criada agora", navegador::voltar, null);

        StackPane check = new StackPane(Icone.de("check", 30, Ui.VERDE_700));
        check.setMinSize(64, 64);
        check.setPrefSize(64, 64);
        check.setMaxSize(64, 64);
        check.setStyle("-fx-background-color: #DCF0E5; -fx-background-radius: 50;");

        Label titulo = Ui.texto("Reserva confirmada", "titulo-tela");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #101413;");
        VBox cabecalho = new VBox(10, check, titulo,
                Ui.texto("Guardada na lista de reservas · Loja Centro", "subtitulo"));
        cabecalho.setAlignment(Pos.CENTER);
        cabecalho.setPadding(new Insets(20, 0, 6, 0));

        int diarias = r.getDiarias();
        double total = diarias * (r.getVeiculoId() == null ? 0 : tarifaDoVeiculo(r));
        Node foto = Ui.foto(r.getVeiculoImagem(), 84, 52);
        VBox textosVeiculo = new VBox(2,
                Ui.texto(r.getVeiculoModelo() == null ? r.getCategoriaNome() : r.getVeiculoModelo(), "forte"),
                Ui.texto((r.getVeiculoPlaca() == null ? "associação automática" : r.getVeiculoPlaca())
                        + " · " + r.getCategoriaNome(), "subtitulo"),
                Ui.texto(diarias + " diárias", "subtitulo"));
        HBox.setHgrow(textosVeiculo, Priority.ALWAYS);
        HBox linhaVeiculo = new HBox(12, foto, textosVeiculo, Componentes.badgeReserva(r.getStatus()));
        linhaVeiculo.setAlignment(Pos.CENTER_LEFT);

        VBox cartaoVeiculo = Componentes.cartao(linhaVeiculo,
                Componentes.divisor(),
                Componentes.linhaValor("Retirada", Ui.dataCompleta(r.getInicio()) + " · " + Ui.hora(r.getInicio()), true),
                Componentes.linhaValor("Devolução", Ui.dataCompleta(r.getFim()) + " · " + Ui.hora(r.getFim()), true),
                Componentes.divisor(),
                Componentes.linhaValor("Total contratado", Ui.moeda(total), true));

        // Linha do tempo
        VBox passos = new VBox(12,
                passo(true, "Reserva confirmada", "hoje · " + Ui.hora(java.time.LocalDateTime.now())),
                passo(false, "Retirada na loja", Ui.data(r.getInicio()) + " às " + Ui.hora(r.getInicio())
                        + " · levar CNH"),
                passo(false, "Devolução", Ui.data(r.getFim()) + " às " + Ui.hora(r.getFim())
                        + " · vistoria e fechamento"));
        VBox cartaoLinha = Componentes.cartao(Ui.rotulo("Linha do tempo"), passos);

        var verReservas = Componentes.primario("Ver em Minhas reservas", null, () -> navegador.ir("c8"));
        var atalhoAgenda = Componentes.icone("calendario", "Agenda", () -> navegador.ir("c8"), true);
        HBox barra = new HBox(10, verReservas, atalhoAgenda);
        HBox.setHgrow(verReservas, Priority.ALWAYS);
        barra.setAlignment(Pos.CENTER);
        VBox areaBarra = new VBox(barra);
        areaBarra.setPadding(new Insets(10, 18, 16, 18));
        areaBarra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox corpo = Layout.corpo(cabecalho, cartaoVeiculo, cartaoLinha);
        corpo.setPadding(new Insets(0, 18, 12, 18));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), areaBarra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private double tarifaDoVeiculo(Reserva r) {
        var v = servico.buscarVeiculoPorId(r.getVeiculoId());
        return v == null ? 0 : v.getValorDiaria();
    }

    private HBox passo(boolean concluido, String titulo, String detalhe) {
        StackPane marcador = new StackPane();
        marcador.setMinSize(18, 18);
        marcador.setPrefSize(18, 18);
        marcador.setMaxSize(18, 18);
        if (concluido) {
            marcador.setStyle("-fx-background-color: #14563D; -fx-background-radius: 50;");
            marcador.getChildren().add(Icone.de("check", 11, Color.WHITE));
        } else {
            marcador.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5; -fx-border-width: 2;"
                    + " -fx-border-radius: 50; -fx-background-radius: 50;");
        }
        VBox textos = new VBox(1, Ui.texto(titulo, concluido ? "forte" : "texto-medio"),
                Ui.texto(detalhe, "subtitulo"));
        HBox linha = new HBox(10, marcador, textos);
        linha.setAlignment(Pos.TOP_LEFT);
        return linha;
    }
}
