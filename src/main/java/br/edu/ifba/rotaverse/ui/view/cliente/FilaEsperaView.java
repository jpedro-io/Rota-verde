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
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** C7 · Fila de espera */
public class FilaEsperaView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public FilaEsperaView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Reserva minha = contexto.getReservaSelecionada();
        if (minha == null) {
            List<Reserva> doCliente = servico.reservasDoCliente(navegador.usuario().getId());
            minha = doCliente.isEmpty() ? null : doCliente.get(0);
        }
        if (minha == null) {
            HBox topo = Layout.topoVoltar("Fila de espera", null, navegador::voltar, null);
            return new VBox(topo, Layout.rolagem(Layout.corpo(
                    Ui.texto("Você não está em nenhuma fila de espera.", "texto"))));
        }
        final Reserva reserva = minha;
        Long categoriaId = reserva.getCategoriaId();
        List<Reserva> fila = servico.consultarFilaDaCategoria(categoriaId);
        int posicao = servico.consultarPosicaoNaFila(reserva.getId());
        int total = fila.size();

        String categoria = reserva.getCategoriaNome() == null ? "categoria" : reserva.getCategoriaNome();
        HBox topo = Layout.topoVoltar("Fila de espera",
                "Categoria " + categoria + " · " + Ui.data(reserva.getInicio()) + " → " + Ui.data(reserva.getFim()),
                navegador::voltar, null);

        Node aviso = Componentes.alerta("Nenhum " + categoria + " livre neste período. Entrando na fila, você "
                + "é avisado e a reserva é confirmada automaticamente quando um veículo for devolvido.");

        // Posição
        Label numeroPosicao = Ui.texto(posicao == 0 ? "—" : posicao + "º", "numero-grande");
        numeroPosicao.setStyle("-fx-font-size: 40px; -fx-font-weight: bold; -fx-text-fill: #14563D;");
        VBox cartaoPosicao = new VBox(6,
                Ui.rotulo("Sua posição agora"),
                numeroPosicao,
                Ui.texto("de " + total + " solicitações · vale a ordem de chegada (FIFO)", "subtitulo"));
        cartaoPosicao.setAlignment(Pos.CENTER);
        cartaoPosicao.getStyleClass().add("card");
        cartaoPosicao.setPadding(new Insets(18, 14, 18, 14));

        // Fila completa
        VBox listaFila = new VBox(0);
        int indice = 1;
        for (Reserva r : fila) {
            boolean eu = r.getId().equals(reserva.getId());
            Node avatar = Ui.avatar(iniciais(r.getClienteNome()), 30, eu);
            VBox textos = new VBox(1,
                    Ui.texto(r.getClienteNome(), "forte"),
                    Ui.texto("solicitou " + Ui.dataHora(r.getOrdemSolicitacao()), "subtitulo"));
            HBox.setHgrow(textos, Priority.ALWAYS);
            Label ordem = Ui.texto(indice + "º", "posicao", indice == 1 ? "posicao-primeiro" : "");
            HBox linha = new HBox(10, avatar, textos, ordem);
            linha.setAlignment(Pos.CENTER_LEFT);
            linha.setPadding(new Insets(10, 12, 10, 12));
            if (eu) linha.setStyle("-fx-background-color: #F0F8F3; -fx-background-radius: 10;");
            listaFila.getChildren().add(linha);
            indice++;
        }
        VBox cartaoFila = new VBox(6);
        cartaoFila.getStyleClass().add("card");
        cartaoFila.getChildren().addAll(Ui.rotulo("Ordem de chegada · fila FIFO da categoria"), listaFila);

        Node nota = Componentes.nota("Promoção automática: quando um " + categoria + " ficar disponível, o 1º da "
                + "fila é confirmado e todo mundo avança uma posição.");

        VBox corpo = Layout.corpo(aviso, cartaoPosicao, cartaoFila, nota);
        corpo.setPadding(new Insets(14, 18, 16, 18));

        var cancelar = Componentes.perigo("Sair da fila", () -> {
            try {
                servico.cancelarReserva(reserva.getId());
                contexto.setReservaSelecionada(null);
                navegador.ir("c8");
            } catch (RuntimeException ex) {
                // A reserva já foi promovida: apenas segue para minhas reservas
                navegador.ir("c8");
            }
        });
        VBox barra = new VBox(cancelar);
        barra.setPadding(new Insets(10, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    static String iniciais(String nome) {
        if (nome == null || nome.isBlank()) return "?";
        String[] p = nome.trim().split("\\s+");
        if (p.length == 1) return p[0].substring(0, 1).toUpperCase();
        return (p[0].substring(0, 1) + p[p.length - 1].substring(0, 1)).toUpperCase();
    }
}
