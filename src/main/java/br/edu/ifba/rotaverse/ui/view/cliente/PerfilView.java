package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Cliente;
import br.edu.ifba.rotaverse.model.Contrato;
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

/** Perfil do usuário */
public class PerfilView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public PerfilView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        String rotaAtiva = switch (user.getPerfil()) {
            case CLIENTE -> "perfil";
            case ATENDENTE -> "a1";
            default -> "g1";
        };

        Node avatar = Ui.avatar(user.getIniciais(), 46, true);
        VBox topo = Layout.topoEscuro(user.getPerfil().getRotulo() + " · Loja Centro",
                user.getNome(), avatar, null);

        VBox corpo = Layout.corpo();
        corpo.setPadding(new Insets(16, 18, 22, 18));

        corpo.getChildren().add(Componentes.cartao(
                Componentes.linhaValor("Perfil", user.getPerfil().getRotulo(), true),
                Componentes.linhaValor("Documento", user.getDocumento(), true),
                Componentes.linhaValor("E-mail", user.getEmail(), true)));

        if (user.getPerfil() == br.edu.ifba.rotaverse.model.Perfil.CLIENTE) {
            Cliente cliente = servico.buscarClientePorId(user.getId());
            long locacoes = servico.contarLocacoesDoCliente(user.getId());
            List<Contrato> historico = servico.historicoDoCliente(user.getId());
            corpo.getChildren().add(Componentes.cartao(
                    Ui.rotulo("Resumo do cliente"),
                    Componentes.linhaValor("Locações concluídas", String.valueOf(locacoes), true),
                    Componentes.linhaValor("Total pago em contratos", Ui.moeda(
                            historico.stream().mapToDouble(ct -> ct.getValorTotal() == null ? 0 : ct.getValorTotal())
                                    .sum()), true),
                    Componentes.linhaValor("Reservas ativas",
                            String.valueOf(servico.reservasDoCliente(user.getId()).size()), true),
                    Componentes.linhaValor("Cliente desde",
                            cliente == null || cliente.getClienteDesde() == null ? "—"
                                    : String.valueOf(cliente.getClienteDesde().getYear()), true)));
        }

        HBox sair = new HBox(Componentes.icone("sair", "Sair", navegador::sair, true),
                Ui.texto("Encerrar sessão e voltar ao login", "texto-medio"));
        sair.setAlignment(Pos.CENTER_LEFT);
        sair.getStyleClass().add("card");
        sair.setOnMouseClicked(e -> navegador.sair());
        sair.setStyle("-fx-cursor: hand;");
        corpo.getChildren().add(sair);

        corpo.getChildren().add(Ui.texto("RotaVerde · trabalho de Estruturas de Dados (Grupo C.2) · "
                + "IFBA Campus Vitória da Conquista", "subtitulo"));

        Node nav = switch (user.getPerfil()) {
            case CLIENTE -> Layout.navInferior(user, rotaAtiva, navegador);
            case ATENDENTE -> Layout.navInferior(user, rotaAtiva, navegador);
            default -> Layout.navInferior(user, rotaAtiva, navegador);
        };

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), nav);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }
}
