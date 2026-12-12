package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Veiculo;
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

import java.time.LocalDate;
import java.util.List;

/** C4 · Detalhe do veículo */
public class DetalheVeiculoView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public DetalheVeiculoView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Veiculo v = contexto.getVeiculoSelecionado();
        if (v == null) {
            v = servico.getVeiculos().isEmpty() ? null : servico.getVeiculos().get(0);
        }
        if (v == null) {
            VBox raiz = new VBox(Layout.topoVoltar("Detalhe do veículo", null, navegador::voltar, null),
                    Layout.rolagem(Layout.corpo(Ui.texto("Nenhum veículo selecionado.", "texto"))));
            return raiz;
        }
        final Veiculo veiculo = v;

        HBox topo = Layout.topoVoltar(veiculo.getModelo(),
                veiculo.getPlaca() + " · " + veiculo.getCategoriaNome() + " · ano " + veiculo.getAno(),
                navegador::voltar,
                Componentes.icone("estrela", "Favoritar", () -> { }, true));

        // Foto grande com selo de status
        Node foto = Ui.foto(veiculo.getImagem(), 394, 168);
        VBox fotoCaixa = new VBox(foto);
        fotoCaixa.setPadding(new Insets(10, 10, 0, 10));
        Node selo = Componentes.badge(veiculo.isDisponivel() ? "Disponível" : "Indisponível",
                veiculo.isDisponivel() ? "badge-verde" : "badge-vermelho");
        VBox camada = new VBox(selo);
        camada.setAlignment(Pos.TOP_LEFT);
        camada.setPadding(new Insets(10, 0, 0, 10));
        javafx.scene.layout.StackPane capa = new javafx.scene.layout.StackPane(fotoCaixa, camada);

        // Atributos
        HBox atributos = new HBox(8,
                atributo("pessoa", veiculo.getLugares() + " lugares"),
                atributo("volante", veiculo.getCambio().getRotulo()),
                atributo("ar", "Ar-cond."));
        HBox atributos2 = new HBox(8, atributo("malas", "5 malas"),
                atributo("combustivel", "Tanque cheio"));

        // Semana do período
        HBox cabecalhoSemana = Componentes.secao("Disponibilidade · semana", "conflito verificado", null);
        HBox dias = new HBox(6);
        LocalDate inicio = contexto.getInicio().toLocalDate();
        for (int i = 0; i < 7; i++) {
            LocalDate dia = inicio.plusDays(i);
            boolean ocupado = false;
            for (var r : servico.getReservasAtivas()) {
                if (veiculo.getId().equals(r.getVeiculoId())
                        && !dia.atTime(12, 0).isBefore(r.getInicio())
                        && !dia.atTime(12, 0).isAfter(r.getFim())) {
                    ocupado = true;
                }
            }
            boolean noPeriodo = !dia.isBefore(contexto.getInicio().toLocalDate())
                    && !dia.isAfter(contexto.getFim().toLocalDate());
            VBox celula = new VBox(2,
                    Ui.texto(Ui.diaSemana(dia), "rotulo"),
                    Ui.texto(String.valueOf(dia.getDayOfMonth()), "forte"));
            celula.setAlignment(Pos.CENTER);
            celula.setMinWidth(48);
            celula.setPrefWidth(48);
            celula.setPadding(new Insets(8, 4, 8, 4));
            celula.setStyle("-fx-background-radius: 10; -fx-background-color: "
                    + (ocupado ? "#FBE3E4" : noPeriodo ? "#07271D" : "#F5F7F6") + ";");
            Label numero = (Label) celula.getChildren().get(1);
            Label semana = (Label) celula.getChildren().get(0);
            semana.setStyle("-fx-text-fill: " + (noPeriodo && !ocupado ? "#B4E0CA" : "#7E8C84")
                    + "; -fx-font-size: 10px; -fx-font-weight: bold;");
            numero.setStyle("-fx-text-fill: " + (noPeriodo && !ocupado ? "#FFFFFF" : ocupado ? "#B4232A" : "#101413")
                    + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            dias.getChildren().add(celula);
        }

        // Valores
        int diarias = contexto.getDiarias();
        double subtotal = diarias * veiculo.getValorDiaria();
        double total = LocadoraService.estimativa(diarias, veiculo.getValorDiaria());

        VBox valores = Componentes.cartao(
                Componentes.linhaValor("Diária (categoria " + veiculo.getCategoriaNome() + ")",
                        Ui.moeda(veiculo.getValorDiaria()), false),
                Componentes.linhaValor(diarias + " diárias · " + Ui.data(contexto.getInicio())
                        + " → " + Ui.data(contexto.getFim()), Ui.moeda(subtotal), false),
                Componentes.linhaValor("Proteção básica", Ui.moeda(LocadoraService.PROTECAO_BASICA), false),
                Componentes.divisor(),
                Componentes.linhaValor("Total estimado", Ui.moeda(total), true));

        Node avisoConflito = veiculo.isDisponivel()
                ? Componentes.nota("Sem conflito de período para estas datas — o veículo pode ser reservado agora.")
                : Componentes.alerta("Este veículo não está livre no período escolhido.");

        VBox corpo = Layout.corpo(capa, atributos, atributos2, cabecalhoSemana, dias, valores, avisoConflito);
        corpo.setSpacing(12);
        corpo.setPadding(new Insets(0, 18, 20, 18));

        // Barra inferior fixa
        HBox preco = new HBox(4, Ui.texto("R$ " + (int) veiculo.getValorDiaria(), "numero-verde"),
                Ui.texto("/dia", "subtitulo"));
        preco.setAlignment(Pos.BASELINE_LEFT);
        VBox precoCaixa = new VBox(1, preco,
                Ui.texto(diarias + " diárias · total estimado " + Ui.moedaCurta(total), "subtitulo"));
        var botao = Componentes.primario("Reservar este período", null, () -> navegador.ir("c5"));
        VBox barra = new VBox(10, precoCaixa, botao);
        barra.setPadding(new Insets(12, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private HBox atributo(String icone, String texto) {
        HBox caixa = new HBox(6, Icone.de(icone, 15, Ui.SUBTEXTO), Ui.texto(texto, "texto-medio"));
        caixa.setAlignment(Pos.CENTER_LEFT);
        caixa.setPadding(new Insets(6, 10, 6, 10));
        caixa.setStyle("-fx-background-color: #F5F7F6; -fx-background-radius: 8;");
        return caixa;
    }
}
