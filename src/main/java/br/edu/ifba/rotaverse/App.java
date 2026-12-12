package br.edu.ifba.rotaverse;

import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.view.atendente.PainelAtendenteView;
import br.edu.ifba.rotaverse.ui.view.cliente.DetalheVeiculoView;
import br.edu.ifba.rotaverse.ui.view.cliente.DisponiveisView;
import br.edu.ifba.rotaverse.ui.view.cliente.FilaEsperaView;
import br.edu.ifba.rotaverse.ui.view.cliente.HistoricoView;
import br.edu.ifba.rotaverse.ui.view.cliente.InicioClienteView;
import br.edu.ifba.rotaverse.ui.view.cliente.MinhasReservasView;
import br.edu.ifba.rotaverse.ui.view.cliente.NovaReservaView;
import br.edu.ifba.rotaverse.ui.view.cliente.PerfilView;
import br.edu.ifba.rotaverse.ui.view.cliente.ReservaConfirmadaView;
import br.edu.ifba.rotaverse.ui.view.gestao.CadastroView;
import br.edu.ifba.rotaverse.ui.view.gestao.FrotaView;
import br.edu.ifba.rotaverse.ui.view.gestao.GestaoView;
import br.edu.ifba.rotaverse.ui.view.gestao.RelatoriosView;
import br.edu.ifba.rotaverse.ui.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.ArrayDeque;
import java.util.Deque;

/** Aplicativo RotaVerde — janela, navegação e sessão */
public class App extends Application implements Navegador {

    private static final double LARGURA = 430;
    private static final double ALTURA = 900;

    private final LocadoraService servico = new LocadoraService();
    private final Contexto contexto = new Contexto();
    private final Deque<javafx.scene.Node> pilha = new ArrayDeque<>();

    private Stage palco;
    private BorderPane moldura;
    private Usuario usuario;
    private javafx.scene.Node telaAtual;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.palco = stage;
        servico.carregar();

        moldura = new BorderPane();
        moldura.getStyleClass().add("moldura");
        StackPane telefone = new StackPane();
        telefone.getStyleClass().add("telefone");
        telefone.setMaxWidth(LARGURA);
        telefone.setMaxHeight(ALTURA);
        telefone.setPrefSize(LARGURA, ALTURA);
        moldura.setCenter(telefone);
        BorderPane.setMargin(telefone, new javafx.geometry.Insets(14));

        Scene cena = new Scene(moldura, LARGURA + 40, ALTURA + 40);
        cena.getStylesheets().add(
                App.class.getResource("/br/edu/ifba/rotaverse/ui/estilo.css").toExternalForm());
        stage.setScene(cena);
        stage.setTitle("RotaVerde · aluguel de veículos");
        stage.setMinWidth(LARGURA + 40);
        stage.setMinHeight(ALTURA + 40);
        try {
            var icone = App.class.getResourceAsStream("/br/edu/ifba/rotaverse/img/compass.png");
            if (icone != null) stage.getIcons().add(new Image(icone));
        } catch (Exception ignorado) {
        // Ícone opcional
        }
        this.telefone = telefone;
        abrirInicial();
        stage.show();
    }

    private StackPane telefone;

    private void abrirInicial() {
        usuario = null;
        trocar(new LoginView(servico, contexto, this).criar());
        System.out.println("[app] RotaVerde iniciado com armazenamento local");
    }

    // Navegação

    @Override
    public void ir(String rota) {
        javafx.scene.Node destino = construir(rota);
        if (destino == null) return;
        if (telaAtual != null && ehRaiz(rota)) {
            pilha.clear();
        } else if (telaAtual != null) {
            pilha.push(telaAtual);
        }
        trocar(destino);
    }

    private boolean ehRaiz(String rota) {
        return switch (rota) {
            case "c2", "c8", "c9", "a1", "g1", "g3", "g2", "g4", "perfil" -> true;
            default -> false;
        };
    }

    @Override
    public void voltar() {
        if (pilha.isEmpty()) {
            ir(rotaInicial());
            return;
        }
        trocar(pilha.pop());
    }

    @Override
    public void sair() {
        abrirInicial();
    }

    private String rotaInicial() {
        if (usuario == null) return "login";
        return switch (usuario.getPerfil()) {
            case CLIENTE -> "c2";
            case ATENDENTE -> "a1";
            default -> "g1";
        };
    }

    private javafx.scene.Node construir(String rota) {
        return switch (rota) {
            case "login" -> new LoginView(servico, contexto, this).criar();
            case "c2" -> new InicioClienteView(servico, contexto, this).criar();
            case "c3" -> new DisponiveisView(servico, contexto, this).criar();
            case "c4" -> new DetalheVeiculoView(servico, contexto, this).criar();
            case "c5" -> new NovaReservaView(servico, contexto, this).criar();
            case "c6" -> new ReservaConfirmadaView(servico, contexto, this).criar();
            case "c7" -> new FilaEsperaView(servico, contexto, this).criar();
            case "c8" -> new MinhasReservasView(servico, contexto, this).criar();
            case "c9" -> new HistoricoView(servico, contexto, this).criar();
            case "perfil" -> new PerfilView(servico, contexto, this).criar();
            case "a1" -> new PainelAtendenteView(servico, contexto, this).criar();
            case "a2" -> new br.edu.ifba.rotaverse.ui.view.atendente.RetiradaView(servico, contexto, this).criar();
            case "a3" -> new br.edu.ifba.rotaverse.ui.view.atendente.DevolucaoView(servico, contexto, this).criar();
            case "a4" -> new br.edu.ifba.rotaverse.ui.view.atendente.CancelamentosView(servico, contexto, this).criar();
            case "g1" -> new GestaoView(servico, contexto, this).criar();
            case "g2" -> new RelatoriosView(servico, contexto, this).criar();
            case "g3" -> new FrotaView(servico, contexto, this).criar();
            case "g4" -> new CadastroView(servico, contexto, this).criar();
            default -> null;
        };
    }

    private void trocar(javafx.scene.Node destino) {
        telaAtual = destino;
        telefone.getChildren().setAll(destino);
    }

    // Sessão

    public void entrar(Usuario usuario) {
        this.usuario = usuario;
        pilha.clear();
        ir(rotaInicial());
    }

    public StackPane getTelefone() { return telefone; }

    @Override
    public Usuario usuario() { return usuario; }

    public Usuario getUsuario() { return usuario; }

    public LocadoraService getServico() { return servico; }

    public Contexto getContexto() { return contexto; }
}
