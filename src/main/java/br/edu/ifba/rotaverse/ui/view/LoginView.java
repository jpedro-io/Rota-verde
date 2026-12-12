package br.edu.ifba.rotaverse.ui.view;

import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Icone;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

/** C1 · Entrada e perfil */
public class LoginView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    private int perfilSelecionado = 0;
    private final Label mensagemErro = Ui.texto("", "subtitulo");

    public LoginView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public VBox criar() {
        // Cabeçalho verde com a marca
        StackPane logo = new StackPane(Icone.de("carro", 22, Color.WHITE));
        logo.setMinSize(42, 42);
        logo.setPrefSize(42, 42);
        logo.setStyle("-fx-background-color: rgba(255,255,255,0.14); -fx-background-radius: 13;");

        Label nomeMarca = Ui.texto("RotaVerde", "topo-titulo");
        nomeMarca.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");
        VBox marcaTexto = new VBox(1, nomeMarca, Ui.texto("aluguel de veículos sem complicação", "topo-sub"));
        HBox marca = new HBox(12, logo, marcaTexto);
        marca.setAlignment(Pos.CENTER_LEFT);

        Label descricao = Ui.texto(
                "Reserve por modelo ou por categoria, acompanhe a fila de espera e retire na loja em poucos toques.",
                "topo-sub");
        descricao.setStyle("-fx-text-fill: #B4E0CA; -fx-font-size: 12.5px;");

        VBox topo = new VBox(18, marca, descricao);
        topo.setPadding(new Insets(26, 22, 30, 22));
        topo.setStyle("-fx-background-color: #07271D; -fx-background-radius: 0 0 26 26;");

        // Cartão de login
        HBox seletor = Componentes.segmentado(
                List.of("Cliente", "Atendente", "Gestão"), 0, indice -> {
                    perfilSelecionado = indice;
                    mensagemErro.setText("");
                });

        TextField login = Componentes.campo("marina.duarte@email.com");
        HBox loginCaixa = comIcone("email", login);

        PasswordField senha = new PasswordField();
        senha.setPromptText("Sua senha");
        senha.getStyleClass().add("campo");
        TextField senhaVisivel = Componentes.campo("Sua senha");
        senhaVisivel.setVisible(false);
        senhaVisivel.setManaged(false);
        StackPane camposSenha = new StackPane(senha, senhaVisivel);
        StackPane olho = new StackPane(Icone.de("olho", 17, Ui.MUTE));
        olho.setStyle("-fx-cursor: hand; -fx-padding: 0 10 0 0;");
        HBox senhaCaixa = new HBox(8, Icone.de("cadeado", 16, Ui.MUTE), camposSenha, olho);
        senhaCaixa.setAlignment(Pos.CENTER_LEFT);
        senhaCaixa.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E3E8E5;"
                + " -fx-border-radius: 10; -fx-padding: 0 4 0 10;");
        HBox.setHgrow(camposSenha, Priority.ALWAYS);
        senha.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 10 4 10 2;");
        senhaVisivel.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 10 4 10 2;");
        senha.textProperty().addListener((o, a, b) -> senhaVisivel.setText(b));
        senhaVisivel.textProperty().addListener((o, a, b) -> senha.setText(b));

        final boolean[] senhaAberta = {false};
        olho.setOnMouseClicked(e -> {
            senhaAberta[0] = !senhaAberta[0];
            senha.setVisible(!senhaAberta[0]);
            senha.setManaged(!senhaAberta[0]);
            senhaVisivel.setVisible(senhaAberta[0]);
            senhaVisivel.setManaged(senhaAberta[0]);
        });

        mensagemErro.setStyle("-fx-text-fill: #B4232A; -fx-font-size: 12px;");
        mensagemErro.setVisible(false);
        mensagemErro.setManaged(false);

        var botaoEntrar = Componentes.primario("Entrar", null, () -> {
            Perfil perfil = switch (perfilSelecionado) {
                case 1 -> Perfil.ATENDENTE;
                case 2 -> Perfil.GESTAO;
                default -> Perfil.CLIENTE;
            };
            String usuarioDigitado = login.getText() == null ? "" : login.getText().trim();
            String senhaDigitada = senha.getText() == null ? "" : senha.getText();
            if (usuarioDigitado.isEmpty() || senhaDigitada.isEmpty()) {
                mostrarErro("Informe e-mail (ou CPF) e senha para entrar.");
                return;
            }
            Usuario autenticado = servico.autenticar(perfil, usuarioDigitado, senhaDigitada);
            if (autenticado == null) {
                mostrarErro("Credenciais inválidas para o perfil " + perfil.getRotulo() + ".");
                return;
            }
            ((br.edu.ifba.rotaverse.App) navegador).entrar(autenticado);
        });

        HBox rodape = new HBox(
                Componentes.link("Esqueci a senha", () -> mostrarErro("No protótipo este fluxo é apenas ilustrativo.")),
                Ui.espaco(),
                Componentes.link("Criar conta", () -> mostrarErro("Cadastro de cliente é feito no balcão (perfil Atendente).")));

        VBox cartao = new VBox(14, seletor,
                Componentes.grupo("E-mail ou CPF", loginCaixa),
                Componentes.grupo("Senha", senhaCaixa),
                mensagemErro, botaoEntrar, rodape);
        cartao.getStyleClass().add("card");
        cartao.setPadding(new Insets(18));

        VBox conteudo = new VBox(0, topo, cartao);
        VBox.setMargin(cartao, new Insets(-16, 16, 0, 16));

        // Rodapé com a loja e o banco
        Node pin = Icone.de("pin", 16, Ui.VERDE_700);
        Label endereco = Ui.texto("Loja Centro · Av. Lauro de Freitas, 210 — Vitória da Conquista/BA",
                "texto-medio");
        HBox local = new HBox(8, pin, endereco);
        local.setAlignment(Pos.TOP_LEFT);
        VBox rodapeLoja = new VBox(6, local, Ui.texto("Armazenamento local · JSON", "subtitulo"));
        rodapeLoja.getStyleClass().add("card-verde");
        rodapeLoja.setPadding(new Insets(12, 14, 12, 14));

        VBox dica = new VBox(2,
                Ui.texto("Acesso de demonstração", "rotulo"),
                Ui.texto("Cliente: marina.duarte@email.com · Atendente: atendente@rotaverse.com · "
                        + "Gestão: gestao@rotaverse.com — senha 123456", "subtitulo"));
        dica.getStyleClass().add("card-soft");
        dica.setPadding(new Insets(10, 12, 10, 12));

        VBox corpo = new VBox(14, conteudo, Ui.espaco(), rodapeLoja, dica);
        corpo.setPadding(new Insets(0, 16, 18, 16));
        corpo.setStyle("-fx-background-color: #F5F7F6;");
        VBox.setVgrow(corpo, Priority.ALWAYS);

        VBox raiz = new VBox(corpo);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(corpo, Priority.ALWAYS);
        return raiz;
    }

    private HBox comIcone(String icone, TextField campo) {
        HBox caixa = new HBox(8, Icone.de(icone, 16, Ui.MUTE), campo);
        caixa.setAlignment(Pos.CENTER_LEFT);
        caixa.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: #E3E8E5;"
                + " -fx-border-radius: 10; -fx-padding: 0 4 0 10;");
        HBox.setHgrow(campo, Priority.ALWAYS);
        campo.setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 10 4 10 2;");
        return caixa;
    }

    private void mostrarErro(String texto) {
        mensagemErro.setText(texto);
        mensagemErro.setVisible(true);
        mensagemErro.setManaged(true);
    }
}
