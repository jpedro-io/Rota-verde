package br.edu.ifba.rotaverse.ui.view.atendente;

import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** A2 · Retirada com checklist */
public class RetiradaView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public RetiradaView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Reserva reserva = contexto.getReservaSelecionada();
        if (reserva == null || servico.consultarFilaDaCategoria(reserva.getCategoriaId()) == null) {
            reserva = null;
        }
        if (reserva == null) {
            List<Reserva> pendentes = servico.retiradasDoDia();
            if (!pendentes.isEmpty()) {
                reserva = pendentes.get(0);
                contexto.setReservaSelecionada(reserva);
            }
        }
        if (reserva == null) {
            HBox topo = Layout.topoVoltar("Retiradas", "Fila FIFO do balcão", navegador::voltar, null);
            VBox raiz = new VBox(topo, Layout.rolagem(Layout.corpo(
                    Componentes.cartao(Ui.texto("Nenhuma retirada pendente.", "forte"),
                            Ui.texto("As reservas confirmadas aparecem aqui na ordem de saída.", "subtitulo"),
                            Componentes.secundario("Voltar ao painel", () -> navegador.ir("a1"))))),
                    Layout.navInferior(navegador.usuario(), "a2", navegador));
            raiz.getStyleClass().add("tela");
            return raiz;
        }
        final Reserva r = reserva;
        var veiculo = servico.buscarVeiculoPorId(r.getVeiculoId());

        HBox topo = Layout.topoVoltar("Retirada · " + r.getCodigo(),
                r.getClienteNome() + cpfDoCliente(r), navegador::voltar,
                Componentes.icone("documento", "Contrato", () -> {
                }, true));

        Node foto = Ui.foto(r.getVeiculoImagem(), 84, 52);
        VBox textos = new VBox(2,
                Ui.texto(r.getVeiculoModelo() == null ? r.getCategoriaNome() : r.getVeiculoModelo(), "forte"),
                Ui.texto((r.getVeiculoPlaca() == null ? "—" : r.getVeiculoPlaca())
                        + " · " + (veiculo == null ? "—" : veiculo.getQuilometragem() + " km"), "subtitulo"),
                Ui.texto(r.getDiarias() + " diárias", "subtitulo"));
        HBox.setHgrow(textos, Priority.ALWAYS);
        Node selo = r.getStatus() == StatusReserva.ESPERA
                ? Componentes.badge("Na fila", "badge-ambar")
                : Componentes.badge("Pronto", "badge-verde");
        HBox linhaVeiculo = new HBox(12, foto, textos, selo);
        linhaVeiculo.setAlignment(Pos.CENTER_LEFT);

        VBox cartaoVeiculo = Componentes.cartao(linhaVeiculo, Componentes.divisor(),
                Componentes.linhaValor("Período reservado", r.getPeriodoCurto(), true),
                Componentes.linhaValor("Tarifa diária", Ui.moeda(veiculo == null ? 0 : veiculo.getValorDiaria()), true));

        // Checklist
        List<String> itens = List.of(
                "CNH física conferida e válida",
                "Contrato assinado pelo cliente",
                "Combustível 100% registrado",
                "Vistoria de saída sem avarias",
                "Fotos dos quatro lados anexadas");
        List<CheckBox> caixas = new ArrayList<>();
        VBox listaChecklist = new VBox(0);
        for (int i = 0; i < itens.size(); i++) {
            CheckBox caixa = new CheckBox(itens.get(i));
            caixa.setSelected(i < 4);
            caixa.setSelected(true);
            if (i == 4) caixa.setSelected(false);
            caixa.getStyleClass().add("check-box");
            caixa.setPadding(new Insets(9, 4, 9, 4));
            caixas.add(caixa);
            listaChecklist.getChildren().add(caixa);
            if (i < itens.size() - 1) listaChecklist.getChildren().add(Componentes.divisor());
        }
        VBox cartaoChecklist = Componentes.cartao(Ui.rotulo("Checklist de saída"), listaChecklist);

        Node nota = Componentes.nota("Ao registrar, o veículo passa a \"alugado\" e sai da fila do dia. "
                + "O contrato começa a contar o prazo.");

        var registrar = Componentes.primario("Registrar retirada agora", "chave", () -> {
            StringBuilder texto = new StringBuilder();
            for (CheckBox caixa : caixas) {
                texto.append(caixa.getText()).append(caixa.isSelected() ? " [x]; " : " [ ]; ");
            }
            try {
                servico.registrarRetirada(r.getId(), texto.toString());
                contexto.setReservaSelecionada(null);
                Alerta.info("Retirada registrada",
                        "Veículo marcado como alugado. Contrato iniciado para " + r.getClienteNome() + ".");
                navegador.ir("a1");
            } catch (RuntimeException ex) {
                Alerta.erro("Não foi possível registrar", ex.getMessage());
            }
        });

        VBox corpo = Layout.corpo(cartaoVeiculo, cartaoChecklist, nota);
        corpo.setPadding(new Insets(14, 18, 12, 18));

        VBox barra = new VBox(registrar);
        barra.setPadding(new Insets(10, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private String cpfDoCliente(Reserva r) {
        var cliente = servico.buscarClientePorId(r.getClienteId());
        return cliente == null ? "" : " · CPF " + cliente.getDocumentoMascarado();
    }

    static class Alerta {
        static void info(String titulo, String mensagem) {
            Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensagem);
            alerta.setHeaderText(titulo);
            alerta.showAndWait();
        }

        static void erro(String titulo, String mensagem) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, mensagem);
            alerta.setHeaderText(titulo);
            alerta.showAndWait();
        }
    }
}
