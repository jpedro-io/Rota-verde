package br.edu.ifba.rotaverse.ui.comp;

import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.model.StatusVeiculo;
import br.edu.ifba.rotaverse.model.Veiculo;
import br.edu.ifba.rotaverse.ui.Icone;
import br.edu.ifba.rotaverse.ui.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Componentes visuais reutilizáveis */
public final class Componentes {

    private Componentes() { }

    // Cartões

    public static VBox cartao(Node... filhos) {
        VBox box = new VBox(10, filhos);
        box.getStyleClass().add("card");
        return box;
    }

    public static VBox cartaoVerde(Node... filhos) {
        VBox box = new VBox(10, filhos);
        box.getStyleClass().add("card-verde");
        return box;
    }

    public static VBox cartaoSoft(Node... filhos) {
        VBox box = new VBox(8, filhos);
        box.getStyleClass().add("card-soft");
        return box;
    }

    public static VBox cartaoEscuro(Node... filhos) {
        VBox box = new VBox(10, filhos);
        box.getStyleClass().add("card-escuro");
        return box;
    }

    // Badges

    public static Label badge(String texto, String classe) {
        Label label = Ui.texto(texto.toUpperCase(Ui.BR), "badge", classe);
        label.setWrapText(false);
        label.setMinWidth(Region.USE_PREF_SIZE);
        label.setMaxWidth(Region.USE_PREF_SIZE);
        label.setMaxHeight(Region.USE_PREF_SIZE);
        label.setPadding(new Insets(4, 8, 4, 8));
        return label;
    }

    public static Label badgeVeiculo(StatusVeiculo status) {
        return switch (status) {
            case DISPONIVEL -> badge("Disponível", "badge-verde");
            case ALUGADO -> badge("Alugado", "badge-escuro");
            case MANUTENCAO -> badge("Manutenção", "badge-vermelho");
        };
    }

    public static Label badgeReserva(StatusReserva status) {
        return switch (status) {
            case CONFIRMADA -> badge("Confirmada", "badge-verde");
            case ESPERA -> badge("Na fila", "badge-ambar");
            case CANCELADA -> badge("Cancelada", "badge-vermelho");
            case FINALIZADA -> badge("Finalizado", "badge-neutro");
        };
    }

    // Avisos

    public static Node aviso(String tipo, String texto) {
        String classe = switch (tipo) {
            case "ambar" -> "aviso-ambar";
            case "vermelho" -> "aviso-vermelho";
            case "verde" -> "aviso-verde";
            default -> "aviso-neutro";
        };
        var cor = switch (tipo) {
            case "ambar" -> Ui.AMBAR;
            case "vermelho" -> Ui.VERMELHO;
            case "verde" -> Ui.VERDE_700;
            default -> Ui.SUBTEXTO;
        };
        String icone = switch (tipo) {
            case "ambar", "vermelho" -> "alerta";
            case "verde" -> "raio";
            default -> "info";
        };
        HBox box = new HBox(10, Icone.de(icone, 18, cor), Ui.texto(texto, "aviso", classe));
        HBox.setHgrow(box.getChildren().get(1), Priority.ALWAYS);
        box.setAlignment(Pos.TOP_LEFT);
        box.getStyleClass().add("aviso");
        box.setPadding(new Insets(12, 14, 12, 14));
        box.setStyle("-fx-background-radius: 12; -fx-background-color: " + switch (tipo) {
            case "ambar" -> "#FFF3D4";
            case "vermelho" -> "#FDF0F0";
            case "verde" -> "#F0F8F3";
            default -> "#F5F7F6";
        } + ";");
        ((Label) box.getChildren().get(1)).setStyle("-fx-text-fill: " + paraHex(cor) + "; -fx-font-size: 12px;");
        return box;
    }

    private static String paraHex(javafx.scene.paint.Color cor) {
        return String.format("#%02X%02X%02X", (int) Math.round(cor.getRed() * 255),
                (int) Math.round(cor.getGreen() * 255), (int) Math.round(cor.getBlue() * 255));
    }

    public static Node nota(String texto) { return aviso("verde", texto); }

    public static Node alerta(String texto) { return aviso("ambar", texto); }

    public static Node erro(String texto) { return aviso("vermelho", texto); }

    public static Node informacao(String texto) { return aviso("neutro", texto); }

    // Botões

    public static Button primario(String texto, String icone, Runnable acao) {
        Button botao = new Button(texto);
        botao.getStyleClass().add("btn-primario");
        botao.setMaxWidth(Double.MAX_VALUE);
        if (icone != null) {
            botao.setGraphic(Icone.de(icone, 17, javafx.scene.paint.Color.WHITE));
            botao.setGraphicTextGap(8);
        }
        if (acao != null) botao.setOnAction(e -> acao.run());
        return botao;
    }

    public static Button secundario(String texto, Runnable acao) {
        Button botao = new Button(texto);
        botao.getStyleClass().add("btn-secundario");
        botao.setMaxWidth(Double.MAX_VALUE);
        if (acao != null) botao.setOnAction(e -> acao.run());
        return botao;
    }

    public static Button perigo(String texto, Runnable acao) {
        Button botao = new Button(texto);
        botao.getStyleClass().add("btn-perigo");
        botao.setMaxWidth(Double.MAX_VALUE);
        if (acao != null) botao.setOnAction(e -> acao.run());
        return botao;
    }

    public static Button icone(String nome, String dica, Runnable acao, boolean claro) {
        Button botao = new Button();
        botao.getStyleClass().add(claro ? "icone-botao" : "icone-botao-escuro");
        botao.setGraphic(Icone.de(nome, 18, claro ? Ui.VERDE_700 : javafx.scene.paint.Color.WHITE));
        botao.setTooltip(new javafx.scene.control.Tooltip(dica));
        if (acao != null) botao.setOnAction(e -> acao.run());
        return botao;
    }

    public static Button link(String texto, Runnable acao) {
        Button botao = new Button(texto);
        botao.getStyleClass().add("btn-ghost");
        if (acao != null) botao.setOnAction(e -> acao.run());
        return botao;
    }

    // Campos

    public static TextField campo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("campo");
        return tf;
    }

    public static TextField campoComIcone(String prompt, String icone) {
        TextField tf = campo(prompt);
        tf.setStyle("-fx-padding: 9 12 9 34;");
        StackPane caixa = new StackPane();
        HBox linha = new HBox(6, Icone.de(icone, 16, Ui.MUTE), tf);
        HBox.setHgrow(tf, Priority.ALWAYS);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E3E8E5;"
                + " -fx-border-radius: 10; -fx-padding: 0 6 0 10;");
        tf.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 10 6 10 2;");
        caixa.getChildren().add(linha);
        // Devolve o campo já com o ícone embutido no layout
        tf.setUserData(caixa);
        return tf;
    }

    public static HBox campoData(java.time.LocalDate data, java.util.function.Consumer<java.time.LocalDate> aoMudar) {
        javafx.scene.control.DatePicker picker = new javafx.scene.control.DatePicker(data);
        picker.setMaxWidth(Double.MAX_VALUE);
        picker.getStyleClass().add("campo-data");
        picker.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-font-size: 13px;");
        HBox.setHgrow(picker, Priority.ALWAYS);
        if (aoMudar != null) {
            picker.valueProperty().addListener((o, anterior, novo) -> {
                if (novo != null) aoMudar.accept(novo);
            });
        }
        HBox caixa = new HBox(8, Icone.de("calendario", 16, Ui.MUTE), picker);
        caixa.setAlignment(Pos.CENTER_LEFT);
        caixa.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E3E8E5;"
                + " -fx-border-radius: 10; -fx-padding: 4 6 4 10;");
        return caixa;
    }

    public static VBox grupo(String rotulo, Node campo) {
        VBox box = new VBox(6, Ui.rotulo(rotulo), campo);
        return box;
    }

    public static <T> ComboBox<T> combo(List<T> itens) {
        ComboBox<T> combo = new ComboBox<>();
        combo.getItems().addAll(itens);
        combo.getStyleClass().add("combo-campo");
        combo.setMaxWidth(Double.MAX_VALUE);
        return combo;
    }

    // Controles

    public static HBox segmentado(List<String> rotulos, int inicial, Consumer<Integer> aoEscolher) {
        HBox caixa = new HBox(2);
        caixa.getStyleClass().add("seg");
        List<Button> botoes = new ArrayList<>();
        for (int i = 0; i < rotulos.size(); i++) {
            Button botao = new Button(rotulos.get(i));
            botao.getStyleClass().add("seg-item");
            botao.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(botao, Priority.ALWAYS);
            botoes.add(botao);
            caixa.getChildren().add(botao);
        }
        int[] atual = {inicial};
        for (int i = 0; i < botoes.size(); i++) {
            int indice = i;
            botoes.get(i).setOnAction(e -> {
                atual[0] = indice;
                for (int j = 0; j < botoes.size(); j++) {
                    botoes.get(j).getStyleClass().remove("seg-ativo");
                }
                botoes.get(indice).getStyleClass().add("seg-ativo");
                aoEscolher.accept(indice);
            });
        }
        botoes.get(inicial).getStyleClass().add("seg-ativo");
        return caixa;
    }

    public static FlowPane chips(List<String> rotulos, String selecionado, Consumer<String> aoEscolher) {
        FlowPane pane = new FlowPane(8, 8);
        for (String rotulo : rotulos) {
            Button chip = new Button(rotulo);
            chip.getStyleClass().add("chip");
            if (rotulo.equals(selecionado)) chip.getStyleClass().add("chip-ativo");
            chip.setOnAction(e -> {
                for (Node n : pane.getChildren()) n.getStyleClass().remove("chip-ativo");
                chip.getStyleClass().add("chip-ativo");
                aoEscolher.accept(rotulo);
            });
            pane.getChildren().add(chip);
        }
        return pane;
    }

    public static HBox chipsFixos(List<String> rotulos, String ativo, Consumer<String> aoEscolher) {
        HBox caixa = new HBox(8);
        for (String rotulo : rotulos) {
            Button chip = new Button(rotulo);
            chip.getStyleClass().add("chip");
            if (rotulo.equals(ativo)) chip.getStyleClass().add("chip-ativo");
            chip.setOnAction(e -> {
                for (Node n : caixa.getChildren()) n.getStyleClass().remove("chip-ativo");
                chip.getStyleClass().add("chip-ativo");
                aoEscolher.accept(rotulo);
            });
            caixa.getChildren().add(chip);
        }
        return caixa;
    }

    // Linhas

    public static HBox secao(String titulo, String acao, Runnable aoClicar) {
        HBox box = new HBox(8, Ui.rotulo(titulo));
        box.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().add(Ui.espaco());
        if (acao != null) box.getChildren().add(link(acao, aoClicar));
        return box;
    }

    public static HBox linhaValor(String esquerda, String direita, boolean forte) {
        HBox box = new HBox(8, Ui.texto(esquerda, forte ? "forte" : "texto-medio"),
                Ui.espaco(), Ui.texto(direita, forte ? "forte" : "texto-medio"));
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static VBox indicador(String rotulo, String valor, String detalhe, javafx.scene.paint.Color corValor) {
        Label valorLabel = Ui.texto(valor, "numero-medio");
        valorLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + paraHex(corValor) + ";");
        VBox box = new VBox(4, Ui.rotulo(rotulo), valorLabel);
        if (detalhe != null && !detalhe.isBlank()) {
            Label det = Ui.texto(detalhe, "subtitulo");
            det.setStyle("-fx-text-fill: #1F8A5F; -fx-font-size: 11px;");
            box.getChildren().add(det);
        }
        box.getStyleClass().addAll("card");
        box.setPadding(new Insets(12, 14, 12, 14));
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    public static HBox linhaVeiculo(Veiculo v, Node direita, Runnable aoClicar) {
        Node foto = Ui.foto(v.getImagem(), 84, 52);
        VBox textos = new VBox(2,
                Ui.texto(v.getModelo(), "forte"),
                Ui.texto(v.getDescricaoCurta(), "subtitulo"));
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(12, foto, textos, direita == null ? new Label() : direita);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().addAll("card", "hover-card");
        linha.setPadding(new Insets(10, 12, 10, 10));
        if (aoClicar != null) {
            linha.setOnMouseClicked(e -> aoClicar.run());
            linha.setStyle("-fx-cursor: hand;");
        }
        return linha;
    }

    public static VBox linhaReserva(Reserva r, String legendaExtra, Node... acoes) {
        Node foto = Ui.foto(r.getVeiculoImagem(), 84, 52);
        VBox textos = new VBox(2,
                Ui.texto((r.getVeiculoModelo() == null ? r.getCategoriaNome() : r.getVeiculoModelo())
                        + " · " + r.getCodigo(), "forte"),
                Ui.texto(legendaExtra, "subtitulo"));
        HBox topo = new HBox(12, foto, textos, Ui.espaco(), badgeReserva(r.getStatus()));
        topo.setAlignment(Pos.CENTER_LEFT);
        VBox cartao = cartao(topo);
        if (acoes.length > 0) {
            HBox barra = new HBox(10, acoes);
            for (Node acao : acoes) HBox.setHgrow(acao, Priority.ALWAYS);
            cartao.getChildren().add(barra);
        }
        return cartao;
    }

    public static HBox linhaContrato(Contrato ct, Node direita) {
        Node foto = Ui.foto(ct.getVeiculoImagem(), 70, 46);
        Label titulo = Ui.texto(ct.getVeiculoModelo(), "forte");
        titulo.setWrapText(false);
        Label periodo = Ui.texto(ct.getCodigo() + " · " + ct.getPeriodoLegenda(), "subtitulo");
        periodo.setWrapText(false);
        VBox textos = new VBox(2, titulo, periodo);
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(12, foto, textos, direita);
        linha.setAlignment(Pos.CENTER_LEFT);
        linha.getStyleClass().addAll("card", "hover-card");
        linha.setPadding(new Insets(10, 12, 10, 10));
        return linha;
    }

    public static HBox linhaRanking(int posicao, String titulo, String subtitulo, String valor,
                                    String iniciais, String imagem) {
        Label numero = Ui.texto(String.valueOf(posicao), "posicao",
                posicao == 1 ? "posicao-primeiro" : "");
        numero.setMinWidth(24);
        numero.setAlignment(Pos.CENTER);
        Node esquerda = imagem != null ? Ui.foto(imagem, 46, 30) : Ui.avatar(iniciais == null ? "?" : iniciais, 26, false);
        VBox textos = new VBox(1, Ui.texto(titulo, "forte"), Ui.texto(subtitulo, "subtitulo"));
        HBox.setHgrow(textos, Priority.ALWAYS);
        Label valorLabel = Ui.texto(valor, "forte");
        valorLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        HBox linha = new HBox(10, numero, esquerda, textos, valorLabel);
        linha.setAlignment(Pos.CENTER_LEFT);
        return linha;
    }

    public static StackPane divisor() {
        Region linha = new Region();
        linha.setMinHeight(1);
        linha.setPrefHeight(1);
        linha.setStyle("-fx-background-color: #E3E8E5;");
        StackPane caixa = new StackPane(linha);
        caixa.setPadding(new Insets(4, 0, 4, 0));
        return caixa;
    }

    public static HBox barraSituacao(int disponiveis, int alugados, int manutencao) {
        int total = Math.max(1, disponiveis + alugados + manutencao);
        HBox barra = new HBox(2);
        barra.setPrefHeight(9);
        barra.getChildren().addAll(
                segmento(disponiveis, total, "#1F8A5F"),
                segmento(alugados, total, "#07271D"),
                segmento(manutencao, total, "#C9D2CC"));
        return barra;
    }

    private static Region segmento(int valor, int total, String cor) {
        Region r = new Region();
        r.setStyle("-fx-background-color: " + cor + "; -fx-background-radius: 4;");
        HBox.setHgrow(r, Priority.ALWAYS);
        r.setPrefWidth(Math.max(4, 300.0 * valor / total));
        return r;
    }

    public static Label legendaBarra(String texto, String cor) {
        Label label = Ui.texto("• " + texto, "subtitulo");
        label.setStyle("-fx-text-fill: " + cor + "; -fx-font-size: 11.5px;");
        return label;
    }
}
