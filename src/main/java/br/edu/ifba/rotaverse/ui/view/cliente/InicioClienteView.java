package br.edu.ifba.rotaverse.ui.view.cliente;

import br.edu.ifba.rotaverse.model.Cliente;
import br.edu.ifba.rotaverse.model.Reserva;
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
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** C2 · Início do cliente */
public class InicioClienteView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    public InicioClienteView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        var user = navegador.usuario();
        Cliente cliente = servico.buscarClientePorId(user.getId());
        String primeiroNome = cliente == null ? user.getPrimeiroNome() : cliente.getPrimeiroNome();

        StackPane avatar = Ui.avatar(user.getIniciais(), 38, true);
        avatar.setStyle("-fx-background-color: #DCF0E5; -fx-background-radius: 50;");

        Node sino = Componentes.icone("sino", "Avisos", () ->
                navegador.ir("c7"), false);

        VBox topo = Layout.topoEscuro("Loja Centro · Vitória da Conquista",
                "Olá, " + primeiroNome, avatar, sino);
        topo.setPadding(new Insets(16, 18, 14, 18));

        // Cartão de busca por período (sobrepõe o cabeçalho)
        HBox datas = new HBox(10,
                new VBox(6, Ui.rotulo("Retirada"),
                        Componentes.campoData(contexto.getInicio().toLocalDate(), data -> {
                            contexto.setInicio(LocalDateTime.of(data, LocalTime.of(10, 0)));
                        })),
                new VBox(6, Ui.rotulo("Devolução"),
                        Componentes.campoData(contexto.getFim().toLocalDate(), data -> {
                            contexto.setFim(LocalDateTime.of(data, LocalTime.of(10, 0)));
                        })));
        for (Node n : datas.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        var botaoBuscar = Componentes.primario("Ver disponibilidade", "busca", () -> {
            if (!contexto.getFim().isAfter(contexto.getInicio())) {
                contexto.setFim(contexto.getInicio().plusDays(1));
            }
            navegador.ir("c3");
        });

        VBox cartaoBusca = new VBox(12, datas, botaoBuscar);
        cartaoBusca.getStyleClass().add("card");
        cartaoBusca.setPadding(new Insets(14, 16, 14, 16));
        cartaoBusca.setStyle("-fx-effect: dropshadow(gaussian, rgba(7,39,29,0.10), 12, 0.1, 0, 3);");

        // Categorias
        List<String> nomesCategorias = new ArrayList<>();
        nomesCategorias.add("Todas");
        servico.getCategorias().forEach(c -> nomesCategorias.add(c.getNome()));
        String categoriaAtiva = "Todas";
        if (contexto.getCategoriaFiltro() != null) {
            var cat = servico.buscarCategoria(contexto.getCategoriaFiltro());
            if (cat != null) categoriaAtiva = cat.getNome();
        }
        HBox chips = Componentes.chipsFixos(
                nomesCategorias.subList(0, Math.min(4, nomesCategorias.size())),
                categoriaAtiva, escolhida -> {
                    contexto.setCategoriaFiltro(null);
                    for (var cat : servico.getCategorias()) {
                        if (cat.getNome().equals(escolhida)) contexto.setCategoriaFiltro(cat.getId());
                    }
                });

        HBox cabecalhoCategorias = Componentes.secao("Categorias", "ver todas", () -> navegador.ir("c3"));

        // Disponíveis agora (fila de prioridade)
        List<Veiculo> disponiveis = servico.disponiveisNoPeriodo(
                contexto.getCategoriaFiltro(), contexto.getInicio(), contexto.getFim());

        HBox cartoes = new HBox(12);
        for (Veiculo v : disponiveis.stream().limit(6).toList()) {
            cartoes.getChildren().add(cartaoVeiculo(v));
        }
        if (disponiveis.isEmpty()) {
            VBox vazio = Componentes.cartao(
                    Ui.texto("Nenhum veículo livre neste período.", "forte"),
                    Ui.texto("Ajuste as datas ou escolha outra categoria — se não houver veículo, "
                            + "sua solicitação entra na fila de espera.", "subtitulo"));
            cartoes.getChildren().add(vazio);
        }
        ScrollPane rolagem = new ScrollPane(cartoes);
        rolagem.getStyleClass().add("rolagem");
        rolagem.setFitToHeight(true);
        rolagem.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rolagem.setPrefHeight(190);
        rolagem.setPannable(true);

        HBox cabecalhoDisponiveis = new HBox(Ui.rotulo("Disponíveis agora"), Ui.espaco(),
                Ui.texto("menor diária primeiro", "subtitulo"));
        cabecalhoDisponiveis.setAlignment(Pos.CENTER_LEFT);

        // Próxima reserva confirmada
        List<Reserva> minhas = servico.reservasDoCliente(user.getId());
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cabecalhoCategorias, chips, cabecalhoDisponiveis, rolagem);
        if (!minhas.isEmpty()) {
            Reserva proxima = minhas.get(0);
            VBox avisoReserva = avisoReserva(proxima);
            conteudo.getChildren().add(avisoReserva);
        }
        Node nota = Componentes.nota("Valores nas telas são estimativas. O valor definitivo é o do contrato, "
                + "calculado na devolução.");
        conteudo.getChildren().add(nota);

        // O cartão de busca fica sobre o limite do cabeçalho escuro
        VBox cabecalho = new VBox(14, topo, cartaoBusca);
        cabecalho.setStyle("-fx-background-color: #07271D;");
        VBox.setMargin(cartaoBusca, new Insets(0, 16, -42, 16));

        VBox corpo = Layout.corpo(conteudo);
        corpo.setPadding(new Insets(58, 18, 22, 18));

        VBox raiz = new VBox(cabecalho, Layout.rolagem(corpo),
                Layout.navInferior(user, "c2", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private VBox avisoReserva(Reserva r) {
        String legenda;
        if (r.getStatus() == br.edu.ifba.rotaverse.model.StatusReserva.ESPERA) {
            int posicao = servico.consultarPosicaoNaFila(r.getId());
            int total = servico.tamanhoDaFila(r.getCategoriaId());
            legenda = "Você é o " + posicao + "º de " + total + " na fila · " + r.getCategoriaNome();
        } else {
            legenda = "Retirada " + Ui.dataHora(r.getInicio()) + " · " + r.getVeiculoPlaca();
        }
        Node chave = Icone.de("chave", 18, Ui.VERDE_700);
        VBox textos = new VBox(2,
                Ui.texto("Reserva " + r.getCodigo() + (r.getStatus() == br.edu.ifba.rotaverse.model.StatusReserva.ESPERA
                        ? " na fila" : " confirmada"), "forte"),
                Ui.texto(legenda, "subtitulo"));
        HBox.setHgrow(textos, Priority.ALWAYS);
        HBox linha = new HBox(10, chave, textos, Icone.de("direita", 16, Ui.MUTE));
        linha.setAlignment(Pos.CENTER_LEFT);
        VBox cartao = new VBox(linha);
        cartao.getStyleClass().add("card-verde");
        cartao.setPadding(new Insets(12, 14, 12, 14));
        cartao.setStyle("-fx-cursor: hand;");
        cartao.setOnMouseClicked(e -> {
            contexto.setReservaSelecionada(r);
            navegador.ir(r.getStatus() == br.edu.ifba.rotaverse.model.StatusReserva.ESPERA ? "c7" : "c8");
        });

        Label titulo = Ui.texto("Acompanhe sua reserva", "rotulo");
        VBox caixa = new VBox(6, titulo, cartao);
        return caixa;
    }

    private VBox cartaoVeiculo(Veiculo v) {
        Node foto = Ui.foto(v.getImagem(), 168, 96);
        HBox linhaPreco = new HBox(6,
                Ui.texto("R$ " + (int) v.getValorDiaria(), "numero-medio"),
                Ui.texto("/dia", "subtitulo"),
                Ui.espaco(),
                Componentes.badge("Livre", "badge-verde"));
        linhaPreco.setAlignment(Pos.BASELINE_LEFT);
        Label modelo = Ui.texto(v.getModelo(), "forte");
        Label descricao = Ui.texto(v.getPlaca() + " · " + v.getCategoriaNome(), "subtitulo");

        VBox cartao = new VBox(8, foto, modelo, descricao, linhaPreco);
        cartao.getStyleClass().add("card");
        cartao.setPadding(new Insets(8, 10, 10, 8));
        cartao.setMinWidth(186);
        cartao.setPrefWidth(186);
        cartao.setStyle("-fx-cursor: hand;");
        cartao.setOnMouseClicked(e -> {
            contexto.setVeiculoSelecionado(v);
            navegador.ir("c4");
        });
        return cartao;
    }
}
