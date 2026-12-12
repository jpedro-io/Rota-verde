package br.edu.ifba.rotaverse.ui.view.atendente;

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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.util.List;

/** A3 · Devolução e vistoria */
public class DevolucaoView {

    private static final double FRANQUIA_PADRAO = 350.00;

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    private boolean avaria = true;

    public DevolucaoView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        Contrato contrato = contexto.getContratoSelecionado();
        if (contrato == null || contrato.isFinalizado()) {
            List<Contrato> ativos = servico.contratosAtivos();
            contrato = ativos.isEmpty() ? null : ativos.get(0);
            contexto.setContratoSelecionado(contrato);
        }
        if (contrato == null) {
            HBox topo = Layout.topoVoltar("Devoluções", "Fila FIFO de contratos em andamento", navegador::voltar, null);
            VBox raiz = new VBox(topo, Layout.rolagem(Layout.corpo(
                    Componentes.cartao(Ui.texto("Nenhum contrato em andamento.", "forte"),
                            Ui.texto("Contratos aparecem aqui depois da retirada registrada.", "subtitulo"),
                            Componentes.secundario("Voltar ao painel", () -> navegador.ir("a1"))))),
                    Layout.navInferior(navegador.usuario(), "a3", navegador));
            raiz.getStyleClass().add("tela");
            return raiz;
        }
        final Contrato ct = contrato;
        LocalDateTime agora = LocalDateTime.now();
        int diarias = LocadoraService.calcularDiarias(ct.getMomentoRetirada(), agora);
        double subtotal = diarias * ct.getTarifaDiaria();
        double total = subtotal + (avaria ? FRANQUIA_PADRAO : 0);

        HBox topo = Layout.topoVoltar("Devolução · " + ct.getCodigo(),
                ct.getVeiculoModelo() + " · " + ct.getVeiculoPlaca() + " · " + ct.getClienteNome(),
                navegador::voltar, null);

        VBox dados = Componentes.cartao(
                Componentes.linhaValor("Retirada registrada", Ui.dataHora(ct.getMomentoRetirada()), true),
                Componentes.linhaValor("Devolução agora", Ui.dataHora(agora), true),
                Componentes.divisor(),
                Componentes.linhaValor("Período cobrado", Ui.plural(diarias, "diária", "diárias"), true));

        // Quilometragem e combustível
        TextField km = Componentes.campo("48.210");
        km.setText(String.valueOf(ct.getQuilometragemDevolucao() == null ? 48210 : ct.getQuilometragemDevolucao()));
        ComboBox<String> combustivel = Componentes.combo(List.of("Cheio", "7/8", "3/4", "1/2", "1/4", "Reserva"));
        combustivel.getSelectionModel().select("7/8");
        HBox linhaCampos = new HBox(10,
                Componentes.grupo("Quilometragem final", km),
                Componentes.grupo("Combustível", combustivel));
        for (Node n : linhaCampos.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        // Vistoria de avarias
        CheckBox vidros = new CheckBox("Vidros, faróis e lanternas íntegros");
        vidros.setSelected(true);
        CheckBox risco = new CheckBox("Risco profundo na porta direita D");
        risco.getStyleClass().add("check-vermelho");
        risco.setSelected(true);
        CheckBox estepe = new CheckBox("Estepe, macaco e triângulo presentes");
        estepe.setSelected(true);

        VBox vistoria = new VBox(0,
                comDivisor(vidros), comDivisor(risco), comDivisor(estepe));

        Runnable recalcular = () -> {
            int d = LocadoraService.calcularDiarias(ct.getMomentoRetirada(), LocalDateTime.now());
            avaria = risco.isSelected();
        };
        risco.selectedProperty().addListener((o, a, b) -> avaria = b);

        VBox cartaoVistoria = Componentes.cartao(Ui.rotulo("Vistoria de avarias"), vistoria);

        VBox cartaoAviso = new VBox(Componentes.alerta("Com avaria, o veículo vai para manutenção e não entra "
                + "na fila de disponibilidade — nenhuma reserva em espera é promovida por este veículo."));

        VBox valores = Componentes.cartao(
                Componentes.linhaValor(diarias + " diárias x " + Ui.moeda(ct.getTarifaDiaria()),
                        Ui.moeda(subtotal), true),
                Componentes.linhaValor("Franquia de avaria",
                        avaria ? Ui.moeda(FRANQUIA_PADRAO) : Ui.moeda(0), true),
                Componentes.divisor(),
                Componentes.linhaValor("Total do contrato", Ui.moeda(total), true));

        var registrar = Componentes.primario("Registrar devolução e fechar", "check", () -> {
            int kmFinal;
            try {
                kmFinal = Integer.parseInt(km.getText().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ex) {
                kmFinal = 0;
            }
            try {
                Contrato fechado = servico.registrarDevolucao(ct.getId(), kmFinal,
                        combustivel.getSelectionModel().getSelectedItem(), risco.isSelected(),
                        FRANQUIA_PADRAO, risco.isSelected()
                                ? "Risco profundo na porta direita D — veículo enviado para manutenção"
                                : "Vistoria sem avarias");
                contexto.setContratoSelecionado(null);
                RetiradaView.Alerta.info("Devolução registrada",
                        "Contrato " + fechado.getCodigo() + " fechado em " + Ui.moeda(fechado.getValorTotal())
                        + "." + (fechado.isAvaria()
                        ? " Veículo enviado para manutenção; a fila não foi promovida."
                        : " Veículo liberado e fila de espera promovida."));
                navegador.ir("a1");
            } catch (RuntimeException ex) {
                RetiradaView.Alerta.erro("Não foi possível registrar", ex.getMessage());
            }
        });

        VBox corpo = Layout.corpo(dados, linhaCampos, cartaoVistoria, cartaoAviso, valores);
        corpo.setPadding(new Insets(14, 18, 12, 18));

        HBox.setHgrow(registrar, Priority.ALWAYS);
        HBox barra = new HBox(registrar);
        barra.setPadding(new Insets(10, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra);
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private VBox comDivisor(CheckBox caixa) {
        caixa.setPadding(new Insets(9, 4, 9, 4));
        VBox caixaBox = new VBox(caixa, Componentes.divisor());
        return caixaBox;
    }
}
