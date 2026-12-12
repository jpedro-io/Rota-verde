package br.edu.ifba.rotaverse.ui.view.atendente;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** A1 · Operação do dia */
public class PainelAtendenteView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public PainelAtendenteView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        String diaSemana = switch (java.time.LocalDate.now().getDayOfWeek()) {
            case MONDAY -> "segunda"; case TUESDAY -> "terça"; case WEDNESDAY -> "quarta";
            case THURSDAY -> "quinta"; case FRIDAY -> "sexta"; case SATURDAY -> "sábado"; default -> "domingo";
        };
        String data = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM"));
        VBox topo = Layout.topoEscuro("Loja Centro · " + diaSemana + ", " + data,
                "Operação do dia", null, Componentes.icone("sino", "Avisos", () -> {
                }, false));

        List<Reserva> retiradas = servico.retiradasDeHoje();
        List<Contrato> devolucoes = servico.contratosAtivos();
        int feitas = (int) Math.max(0, servico.getReservasAtivas().stream()
                .filter(r -> r.getStatus() == StatusReserva.FINALIZADA).count());

        HBox linha1 = new HBox(10,
                Componentes.indicador("Retiradas hoje", String.valueOf(Math.max(retiradas.size(), 0)),
                        retiradas.isEmpty() ? null : "fila FIFO do dia", Ui.INK),
                Componentes.indicador("Devoluções hoje", String.valueOf(devolucoes.size()),
                        devolucoes.isEmpty() ? null : "fila FIFO de vistoria", Ui.INK));
        HBox linha2 = new HBox(10,
                Componentes.indicador("Reservas em fila", String.valueOf(servico.totalReservasEmFila()),
                        null, Ui.INK),
                Componentes.indicador("Avarias abertas", String.valueOf(servico.avariasAbertas()),
                        null, Ui.VERMELHO));

        VBox corpo = Layout.corpo(linha1, linha2);
        corpo.setPadding(new Insets(16, 18, 22, 18));

        // Próximas retiradas
        corpo.getChildren().add(Componentes.secao("Próximas retiradas", "fila FIFO do dia", null));
        if (retiradas.isEmpty()) {
            corpo.getChildren().add(Componentes.cartao(
                    Ui.texto("Nenhuma retirada pendente hoje.", "texto-medio")));
        }
        int ordem = 1;
        for (Reserva r : retiradas) {
            VBox linha = linhaOperacao(Ui.hora(r.getInicio()), r.getClienteNome(),
                    (r.getVeiculoModelo() == null ? r.getCategoriaNome() : r.getVeiculoModelo())
                            + " · " + r.getCodigo()
                            + (r.getVeiculoPlaca() == null ? "" : " · " + r.getVeiculoPlaca()),
                    r.getStatus() == StatusReserva.ESPERA
                            ? Componentes.badge("Na fila", "badge-ambar")
                            : Componentes.badge("Pronto", "badge-verde"));
            final Reserva reserva = r;
            linha.setOnMouseClicked(e -> {
                contexto.setReservaSelecionada(reserva);
                navegador.ir("a2");
            });
            linha.setStyle("-fx-cursor: hand;");
            corpo.getChildren().add(linha);
            ordem++;
        }

        // Devoluções previstas
        corpo.getChildren().add(Componentes.secao("Devoluções previstas", "fila FIFO", null));
        if (devolucoes.isEmpty()) {
            corpo.getChildren().add(Componentes.cartao(
                    Ui.texto("Nenhum contrato em andamento.", "texto-medio")));
        }
        for (Contrato ct : devolucoes) {
            var reserva = servico.getReservasAtivas().stream()
                    .filter(r -> r.getId().equals(ct.getReservaId())).findFirst().orElse(null);
            String horaPrevista = reserva == null ? "—" : Ui.hora(reserva.getFim());
            VBox linha = linhaOperacao(horaPrevista, ct.getClienteNome(),
                    ct.getVeiculoModelo() + " · " + ct.getCodigo()
                            + (ct.isAvaria() ? " · avaria" : ""),
                    Componentes.badge("Vistoria", "badge-ambar"));
            final Contrato contrato = ct;
            linha.setOnMouseClicked(e -> {
                contexto.setContratoSelecionado(contrato);
                navegador.ir("a3");
            });
            linha.setStyle("-fx-cursor: hand;");
            corpo.getChildren().add(linha);
        }

        corpo.getChildren().add(Componentes.nota("A lista de retiradas respeita a ordem de chegada das reservas "
                + "confirmadas. Cancelamentos no balcão estão na aba Retiradas › Cancelamentos."));

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), Layout.navInferior(user, "a1", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private VBox linhaOperacao(String hora, String nome, String detalhe, Node selo) {
        VBox colunaHora = new VBox(Ui.texto(hora, "forte"));
        colunaHora.setMinWidth(46);
        VBox textos = new VBox(2, Ui.texto(nome, "forte"), Ui.texto(detalhe, "subtitulo"));
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox conteudo = new HBox(12, colunaHora, textos, selo);
        conteudo.setAlignment(Pos.CENTER_LEFT);
        VBox cartao = new VBox(conteudo);
        cartao.getStyleClass().addAll("card", "hover-card");
        cartao.setPadding(new Insets(12, 14, 12, 14));
        return cartao;
    }
}
