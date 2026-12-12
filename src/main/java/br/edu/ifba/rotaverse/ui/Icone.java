package br.edu.ifba.rotaverse.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.util.Map;

/** Ícones em SVG */
public final class Icone {

    private static final Map<String, String> CAMINHOS = Map.ofEntries(
            Map.entry("home", "M3 11 L12 3 L21 11 M5 10 V21 H9.5 V15 H14.5 V21 H19 V10"),
            Map.entry("calendario", "M4 6 H20 V20 H4 Z M4 10 H20 M8 3 V7 M16 3 V7"),
            Map.entry("relogio", "M12 3 A9 9 0 1 1 11.99 3 M12 7 V12 L15.5 14"),
            Map.entry("usuario", "M6.5 21 V20 A5.5 5.5 0 0 1 17.5 20 V21 M12 4 A4 4 0 1 1 12 12 A4 4 0 1 1 12 4"),
            Map.entry("pessoa", "M12 4 A4 4 0 1 1 12 12 A4 4 0 1 1 12 4 M4 21 A8 8 0 0 1 20 21"),
            Map.entry("pin", "M12 22 C12 22 5 15 5 10 A7 7 0 1 1 19 10 C19 15 12 22 12 22 M12 7 A3 3 0 1 1 12 13 A3 3 0 1 1 12 7"),
            Map.entry("sino", "M6 18 V11 A6 6 0 0 1 18 11 V18 L20 20 H4 Z M10 20 A2 2 0 0 0 14 20"),
            Map.entry("filtro", "M4 6 H20 L14 13 V20 L10 18 V13 Z"),
            Map.entry("carro", "M3 15 H21 M5 15 L7.5 9 H16.5 L19 15 M6 15 V18 M18 15 V18 M9 12 H15"),
            Map.entry("chave", "M14.5 4 A5 5 0 1 1 14.5 14 A5 5 0 1 1 14.5 4 M10.5 10.5 L3 18 M5 16 L7 18"),
            Map.entry("grafico", "M4 20 V13 M9.3 20 V7 M14.6 20 V10 M20 20 V4"),
            Map.entry("documento", "M6 3 H15 L19 7 V21 H6 Z M15 3 V7 H19 M9 12 H16 M9 16 H14"),
            Map.entry("mais", "M12 5 V19 M5 12 H19"),
            Map.entry("check", "M4 12.5 L9.5 18 L20 6"),
            Map.entry("x", "M6 6 L18 18 M18 6 L6 18"),
            Map.entry("direita", "M9 5 L16 12 L9 19"),
            Map.entry("esquerda", "M15 5 L8 12 L15 19"),
            Map.entry("busca", "M10.5 3.5 A7 7 0 1 1 10.5 17.5 A7 7 0 1 1 10.5 3.5 M15.6 15.6 L21 21"),
            Map.entry("estrela", "M12 3 L14.6 9.2 L21 9.7 L16.1 14 L17.5 20.3 L12 17 L6.5 20.3 L7.9 14 L3 9.7 L9.4 9.2 Z"),
            Map.entry("download", "M12 3 V15 M7 11 L12 16 L17 11 M4 20 H20"),
            Map.entry("info", "M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 M12 11 V16 M12 8 V8.2"),
            Map.entry("alerta", "M12 3 L22 20.5 H2 Z M12 9.5 V14.5 M12 17.2 V17.4"),
            Map.entry("olho", "M2 12 C6 6 18 6 22 12 C18 18 6 18 2 12 M12 9 A3 3 0 1 1 12 15 A3 3 0 1 1 12 9"),
            Map.entry("cadeado", "M6 11 H18 V21 H6 Z M9 11 V7.5 A3 3 0 0 1 15 7.5 V11"),
            Map.entry("email", "M3 5 H21 V19 H3 Z M3 5 L12 13 L21 5"),
            Map.entry("grade", "M4 4 H10 V10 H4 Z M14 4 H20 V10 H14 Z M4 14 H10 V20 H4 Z M14 14 H20 V20 H14 Z"),
            Map.entry("recarregar", "M20 12 A8 8 0 1 1 12 4 M20 4 V10 H14"),
            Map.entry("raio", "M13 2 L4.5 14 H11 L10 22 L20 9 H13 Z"),
            Map.entry("seta", "M4 12 H19 M13 6 L19 12 L13 18"),
            Map.entry("volante", "M12 3 A9 9 0 1 1 12 21 A9 9 0 1 1 12 3 M12 12 V21 M3.6 10.5 H20.4 M8.5 6.5 A6 6 0 0 1 15.5 6.5"),
            Map.entry("raio2", "M12 2 V6 M12 18 V22 M2 12 H6 M18 12 H22 M5 5 L8 8 M16 16 L19 19 M19 5 L16 8 M8 16 L5 19"),
            Map.entry("cadeira", "M6 4 V15 H18 V4 M6 15 V20 M18 15 V20 M9 8 H15"),
            Map.entry("ar", "M3 12 H14 A3 3 0 1 0 11 9 M3 7 H10 M3 17 H13"),
            Map.entry("porta", "M4 21 V4 H15 V21 M15 12 H20 M15 12 L18 9 M15 12 L18 15"),
            Map.entry("malas", "M4 8 H20 V19 H4 Z M9 8 V5 H15 V8 M9 12 V15 M15 12 V15"),
            Map.entry("combustivel", "M5 21 V4 H14 V21 M5 11 H14 M16 8 H19 V18 A2 2 0 0 1 15 18 V13"),
            Map.entry("sair", "M10 4 H5 V20 H10 M15 8 L20 12 L15 16 M20 12 H9")
    );

    private Icone() { }

    public static Node de(String nome, double tamanho, Color cor) {
        String caminho = CAMINHOS.getOrDefault(nome, CAMINHOS.get("info"));
        SVGPath svg = new SVGPath();
        svg.setContent(caminho);
        svg.setFill(null);
        svg.setStroke(cor);
        svg.setStrokeWidth(1.7);
        svg.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        svg.setStrokeLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        double escala = tamanho / 24.0;
        svg.setScaleX(escala);
        svg.setScaleY(escala);
        Group grupo = new Group(svg);
        StackPane caixa = new StackPane(grupo);
        caixa.setMinSize(tamanho, tamanho);
        caixa.setPrefSize(tamanho, tamanho);
        caixa.setMaxSize(tamanho, tamanho);
        caixa.setPickOnBounds(true);
        return caixa;
    }

    public static Node cheio(String nome, double tamanho, Color cor) {
        String caminho = CAMINHOS.getOrDefault(nome, CAMINHOS.get("info"));
        SVGPath svg = new SVGPath();
        svg.setContent(caminho);
        svg.setFill(cor);
        svg.setStroke(cor);
        svg.setStrokeWidth(1.2);
        double escala = tamanho / 24.0;
        svg.setScaleX(escala);
        svg.setScaleY(escala);
        StackPane caixa = new StackPane(new Group(svg));
        caixa.setMinSize(tamanho, tamanho);
        caixa.setPrefSize(tamanho, tamanho);
        caixa.setMaxSize(tamanho, tamanho);
        return caixa;
    }
}
