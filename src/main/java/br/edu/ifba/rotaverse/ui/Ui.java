package br.edu.ifba.rotaverse.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Cores, formatação e utilidades visuais */
public final class Ui {

    public static final Locale BR = new Locale("pt", "BR");

    // Paleta do protótipo
    public static final Color VERDE_950 = Color.web("#07271D");
    public static final Color VERDE_800 = Color.web("#0F4431");
    public static final Color VERDE_700 = Color.web("#14563D");
    public static final Color VERDE_500 = Color.web("#1F8A5F");
    public static final Color VERDE_400 = Color.web("#3BA578");
    public static final Color VERDE_200 = Color.web("#B4E0CA");
    public static final Color VERDE_100 = Color.web("#DCF0E5");
    public static final Color VERDE_50 = Color.web("#F0F8F3");
    public static final Color INK = Color.web("#101413");
    public static final Color SUBTEXTO = Color.web("#48564E");
    public static final Color MUTE = Color.web("#7E8C84");
    public static final Color LINHA = Color.web("#E3E8E5");
    public static final Color AMBAR = Color.web("#8A5A00");
    public static final Color VERMELHO = Color.web("#B4232A");

    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DIA_MES_HORA = DateTimeFormatter.ofPattern("dd/MM HH'h'mm");
    private static final DateTimeFormatter DIA_MES_ANO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Ui() { }

    // Formatação

    private static final java.text.DecimalFormatSymbols SIMBOLOS =
            java.text.DecimalFormatSymbols.getInstance(BR);

    public static String moeda(double valor) {
        java.text.DecimalFormat formato = new java.text.DecimalFormat("#,##0.00", SIMBOLOS);
        return "R$ " + formato.format(valor);
    }

    public static String moedaCurta(double valor) {
        if (valor >= 1000) {
            java.text.DecimalFormat formato = new java.text.DecimalFormat("#,##0.0", SIMBOLOS);
            return "R$ " + formato.format(valor / 1000) + " mil";
        }
        return moeda(valor);
    }

    public static String dataHora(LocalDateTime valor) {
        return valor == null ? "—" : valor.format(DIA_MES_HORA);
    }

    public static String data(LocalDateTime valor) {
        return valor == null ? "—" : valor.format(DIA_MES);
    }

    public static String dataCompleta(LocalDateTime valor) {
        return valor == null ? "—" : valor.format(DIA_MES_ANO);
    }

    public static String hora(LocalDateTime valor) {
        return valor == null ? "--:--" : valor.format(HORA);
    }

    public static String diaSemana(LocalDate data) {
        switch (data.getDayOfWeek()) {
            case MONDAY: return "SEG";
            case TUESDAY: return "TER";
            case WEDNESDAY: return "QUA";
            case THURSDAY: return "QUI";
            case FRIDAY: return "SEX";
            case SATURDAY: return "SÁB";
            default: return "DOM";
        }
    }

    public static String plural(long valor, String singular, String plural) {
        return valor + " " + (valor == 1 ? singular : plural);
    }

    public static String semAcento(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    // Construção de nós

    public static Label texto(String conteudo, String... classes) {
        Label label = new Label(conteudo);
        label.getStyleClass().addAll(classes);
        label.setWrapText(true);
        return label;
    }

    public static Label rotulo(String conteudo) { return texto(conteudo.toUpperCase(BR), "rotulo"); }

    public static Region espaco() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region vespaco(double altura) {
        Region r = new Region();
        r.setMinHeight(altura);
        r.setPrefHeight(altura);
        return r;
    }

    public static HBox linha(double espacamento, Node... filhos) {
        HBox box = new HBox(espacamento, filhos);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static VBox coluna(double espacamento, Node... filhos) {
        VBox box = new VBox(espacamento, filhos);
        return box;
    }

    public static VBox coluna(double espacamento, Pos alinhamento, Node... filhos) {
        VBox box = new VBox(espacamento, filhos);
        box.setAlignment(alinhamento);
        return box;
    }

    public static HBox empurrar(Node esquerda, Node direita) {
        HBox box = new HBox(esquerda, espaco(), direita);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public static VBox margem(Node filho, double topo, double direita, double baixo, double esquerda) {
        VBox box = new VBox(filho);
        box.setPadding(new Insets(topo, direita, baixo, esquerda));
        return box;
    }

    public static Node foto(String nomeImagem, double largura, double altura) {
        ImageView view = new ImageView();
        try (var in = Ui.class.getResourceAsStream("/br/edu/ifba/rotaverse/img/" + nome(nomeImagem) + ".png")) {
            if (in != null) view.setImage(new Image(in));
        } catch (Exception ignorado) {
        // Imagem ausente: o fundo cinza do cartão já resolve
        }
        view.setFitWidth(largura);
        view.setFitHeight(altura);
        view.setPreserveRatio(false);
        view.setSmooth(true);
        if (view.getImage() != null) {
            double alvo = largura / altura;
            double original = view.getImage().getWidth() / view.getImage().getHeight();
            if (original > alvo) {
                double w = view.getImage().getHeight() * alvo;
                view.setViewport(new javafx.geometry.Rectangle2D(
                        (view.getImage().getWidth() - w) / 2, 0, w, view.getImage().getHeight()));
            } else {
                double h = view.getImage().getWidth() / alvo;
                view.setViewport(new javafx.geometry.Rectangle2D(
                        0, (view.getImage().getHeight() - h) / 2, view.getImage().getWidth(), h));
            }
        }
        StackPane caixa = new StackPane(view);
        caixa.setMinSize(largura, altura);
        caixa.setPrefSize(largura, altura);
        caixa.setMaxSize(largura, altura);
        caixa.setStyle("-fx-background-color: #EFEEEB; -fx-background-radius: 10;");
        Rectangle recorte = new Rectangle(largura, altura);
        recorte.setArcWidth(20);
        recorte.setArcHeight(20);
        caixa.setClip(recorte);
        return caixa;
    }

    private static String nome(String imagem) {
        if (imagem == null || imagem.isBlank()) return "hb20";
        String minusculo = imagem.toLowerCase(Locale.ROOT);
        return switch (minusculo) {
            case "compass", "corolla", "hb20", "hb20_b", "sedan", "picape", "compass_card", "compass_hero" -> minusculo;
            default -> "hb20";
        };
    }

    public static StackPane avatar(String iniciais, double tamanho, boolean escuro) {
        Label label = texto(iniciais, escuro ? "avatar-escuro" : "avatar");
        label.setMinSize(tamanho, tamanho);
        label.setPrefSize(tamanho, tamanho);
        label.setAlignment(Pos.CENTER);
        StackPane caixa = new StackPane(label);
        caixa.setMinSize(tamanho, tamanho);
        caixa.setPrefSize(tamanho, tamanho);
        caixa.setMaxSize(tamanho, tamanho);
        caixa.setStyle("-fx-background-radius: 50;");
        label.setStyle("-fx-background-radius: 50; -fx-font-size: " + Math.round(tamanho / 3.0) + "px;"
                + (escuro ? "-fx-background-color: #07271D; -fx-text-fill: white;"
                          : "-fx-background-color: #DCF0E5; -fx-text-fill: #14563D;"));
        return caixa;
    }
}
