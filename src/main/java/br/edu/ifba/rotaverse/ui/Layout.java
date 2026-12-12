package br.edu.ifba.rotaverse.ui;

import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** Moldura das telas: cabeçalho, rolagem e barra inferior */
public final class Layout {

    private Layout() { }

    public static VBox topoEscuro(String sobretitulo, String titulo, Node avatar, Node acaoDireita) {
        VBox textos = new VBox(3);
        if (sobretitulo != null) {
            Label sub = Ui.texto(sobretitulo, "topo-sub");
            textos.getChildren().add(sub);
        }
        textos.getChildren().add(Ui.texto(titulo, "topo-titulo"));
        HBox linha = new HBox(12, avatar == null ? new Label() : avatar, textos, Ui.espaco());
        linha.setAlignment(Pos.CENTER_LEFT);
        if (acaoDireita != null) linha.getChildren().add(acaoDireita);
        VBox topo = new VBox(linha);
        topo.getStyleClass().add("topo");
        topo.setPadding(new Insets(16, 18, 20, 18));
        return topo;
    }

    public static HBox topoVoltar(String titulo, String subtitulo, Runnable voltar, Node acaoDireita) {
        Button botaoVoltar = Componentes.icone("esquerda", "Voltar", voltar, true);
        VBox textos = new VBox(2, Ui.texto(titulo, "titulo-tela"));
        if (subtitulo != null) textos.getChildren().add(Ui.texto(subtitulo, "subtitulo"));
        HBox linha = new HBox(12, botaoVoltar, textos, Ui.espaco());
        linha.setAlignment(Pos.CENTER_LEFT);
        if (acaoDireita != null) linha.getChildren().add(acaoDireita);
        linha.getStyleClass().add("topo-claro");
        return linha;
    }

    public static ScrollPane rolagem(Node conteudo) {
        ScrollPane painel = new ScrollPane(conteudo);
        painel.getStyleClass().add("rolagem");
        painel.setFitToWidth(true);
        painel.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        painel.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(painel, Priority.ALWAYS);
        return painel;
    }

    public static VBox corpo(Node... filhos) {
        VBox box = new VBox(14, filhos);
        box.setPadding(new Insets(16, 18, 22, 18));
        box.setFillWidth(true);
        return box;
    }

    public static VBox tela(Node topo, Node conteudo, Node navInferior) {
        VBox raiz = new VBox();
        raiz.getStyleClass().add("tela");
        raiz.setFillWidth(true);
        if (topo != null) raiz.getChildren().add(topo);
        raiz.getChildren().add(rolagem(conteudo));
        if (navInferior != null) raiz.getChildren().add(navInferior);
        return raiz;
    }

    public static HBox navInferior(Usuario usuario, String rotaAtiva, Navegador navegador) {
        HBox barra = new HBox();
        barra.getStyleClass().add("nav");
        barra.setAlignment(Pos.CENTER);

        List<String[]> itens = switch (usuario.getPerfil()) {
            case CLIENTE -> List.of(
                    new String[]{"home", "Início", "c2"},
                    new String[]{"calendario", "Reservas", "c8"},
                    new String[]{"relogio", "Histórico", "c9"},
                    new String[]{"usuario", "Perfil", "perfil"});
            case ATENDENTE -> List.of(
                    new String[]{"grade", "Painel", "a1"},
                    new String[]{"chave", "Retiradas", "a2"},
                    new String[]{"volante", "Devoluções", "a3"},
                    new String[]{"usuario", "Perfil", "perfil"});
            default -> List.of(
                    new String[]{"grafico", "Painel", "g1"},
                    new String[]{"carro", "Frota", "g3"},
                    new String[]{"documento", "Relatórios", "g2"},
                    new String[]{"mais", "Cadastro", "g4"});
        };

        for (String[] item : itens) {
            boolean ativo = item[2].equals(rotaAtiva);
            Button botao = new Button(item[1]);
            botao.getStyleClass().add("nav-item");
            if (ativo) botao.getStyleClass().add("nav-ativo");
            botao.setGraphic(Icone.de(item[0], 21, ativo ? Ui.VERDE_700 : Ui.MUTE));
            botao.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(botao, Priority.ALWAYS);
            botao.setOnAction(e -> navegador.ir(item[2]));
            barra.getChildren().add(botao);
        }
        return barra;
    }

    public static StackPane sobreposto(Node topo, Node cartao) {
        VBox base = new VBox(topo, cartao);
        base.setSpacing(-18);
        StackPane caixa = new StackPane(base);
        caixa.setAlignment(Pos.TOP_CENTER);
        VBox.setMargin(base.getChildren().get(1), new Insets(0, 16, 0, 16));
        return caixa;
    }

    public static Region vazio(double altura) {
        Region r = new Region();
        r.setMinHeight(altura);
        return r;
    }

    public static Color cor(Color cor) { return cor; }
}
