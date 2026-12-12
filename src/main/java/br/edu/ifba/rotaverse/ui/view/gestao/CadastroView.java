package br.edu.ifba.rotaverse.ui.view.gestao;

import br.edu.ifba.rotaverse.model.Cambio;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;
import br.edu.ifba.rotaverse.service.LocadoraService;
import br.edu.ifba.rotaverse.ui.Contexto;
import br.edu.ifba.rotaverse.ui.Layout;
import br.edu.ifba.rotaverse.ui.Navegador;
import br.edu.ifba.rotaverse.ui.Ui;
import br.edu.ifba.rotaverse.ui.comp.Componentes;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/** G4 · Cadastrar veículo */
public class CadastroView {

    private final LocadoraService servico;
    private final Contexto contexto;
    private final Navegador navegador;

    private final Label mensagem = Ui.texto("", "subtitulo");

    public CadastroView(LocadoraService servico, Contexto contexto, Navegador navegador) {
        this.servico = servico;
        this.contexto = contexto;
        this.navegador = navegador;
    }

    public Node criar() {
        HBox topo = Layout.topoVoltar("Cadastrar veículo", "Entra na frota da Loja Centro",
                navegador::voltar, null);

        TextField placa = Componentes.campo("RQV-4A87");
        ComboBox<Integer> ano = Componentes.combo(anos());
        ano.getSelectionModel().select(Integer.valueOf(java.time.LocalDate.now().getYear()));
        HBox linhaPlacaAno = new HBox(10,
                Componentes.grupo("Placa", placa),
                Componentes.grupo("Ano", ano));
        for (Node n : linhaPlacaAno.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        TextField modelo = Componentes.campo("Ex.: Hyundai HB20 Sense 1.0");
        ComboBox<CategoriaVeiculo> categoria = Componentes.combo(servico.getCategorias());
        categoria.getSelectionModel().selectFirst();

        TextField tarifa = Componentes.campo("89,00");
        if (categoria.getSelectionModel().getSelectedItem() != null) {
            tarifa.setText(String.format("%.2f", categoria.getSelectionModel().getSelectedItem().getTarifaBase())
                    .replace('.', ','));
        }
        categoria.valueProperty().addListener((o, anterior, novo) -> {
            if (novo != null) tarifa.setText(String.format("%.2f", novo.getTarifaBase()).replace('.', ','));
        });

        ComboBox<Cambio> cambio = Componentes.combo(List.of(Cambio.values()));
        cambio.getSelectionModel().selectFirst();
        HBox linhaCambio = new HBox(10, Componentes.grupo("Câmbio", cambio));
        HBox.setHgrow(linhaCambio.getChildren().get(0), Priority.ALWAYS);

        // Chips das categorias existentes
        FlowPane chipsCategorias = new FlowPane(8, 8);
        for (CategoriaVeiculo cat : servico.getCategorias()) {
            Label chip = Ui.texto(cat.getNome() + " · R$ " + (int) cat.getTarifaBase(), "chip", "chip-claro");
            chip.setOnMouseClicked(e -> {
                categoria.getSelectionModel().select(cat);
                tarifa.setText(String.format("%.2f", cat.getTarifaBase()).replace('.', ','));
            });
            chip.setStyle("-fx-cursor: hand;");
            chipsCategorias.getChildren().add(chip);
        }
        var nova = Ui.texto("+ Nova", "chip");
        nova.setStyle("-fx-cursor: hand;");
        nova.setOnMouseClicked(e -> cadastrarCategoria());
        chipsCategorias.getChildren().add(nova);

        Node nota = Componentes.nota("Ao cadastrar, o veículo entra na fila de prioridade da categoria — "
                + "atendimento por menor diária, com desempate pela placa.");

        mensagem.setStyle("-fx-text-fill: #B4232A; -fx-font-size: 12px;");
        mensagem.setVisible(false);
        mensagem.setManaged(false);

        var salvar = Componentes.primario("Cadastrar veículo", "mais", () -> {
            try {
                double valor = Double.parseDouble(tarifa.getText().replace(",", ".").replaceAll("[^0-9.]", ""));
                CategoriaVeiculo selecionada = categoria.getSelectionModel().getSelectedItem();
                if (placa.getText() == null || placa.getText().isBlank()) {
                    throw new IllegalArgumentException("Informe a placa do veículo.");
                }
                if (modelo.getText() == null || modelo.getText().isBlank()) {
                    throw new IllegalArgumentException("Informe o modelo do veículo.");
                }
                if (selecionada == null) {
                    throw new IllegalArgumentException("Escolha uma categoria.");
                }
                servico.cadastrarVeiculo(placa.getText().trim(), modelo.getText().trim(),
                        ano.getSelectionModel().getSelectedItem(),
                        selecionada.getId(), valor,
                        cambio.getSelectionModel().getSelectedItem(), 5);
                RetiradaViewAlerta.info("Veículo cadastrado",
                        placa.getText().toUpperCase() + " entrou na frota e já está disponível "
                                + "na fila de prioridade da categoria " + selecionada.getNome() + ".");
                navegador.ir("g3");
            } catch (NumberFormatException ex) {
                mostrar("Tarifa diária inválida. Use, por exemplo, 89,00.");
            } catch (RuntimeException ex) {
                mostrar(ex.getMessage());
            }
        });

        VBox corpo = Layout.corpo(linhaPlacaAno,
                Componentes.grupo("Modelo", modelo),
                Componentes.grupo("Categoria", categoria),
                Componentes.grupo("Tarifa diária (R$)", tarifa),
                linhaCambio,
                Componentes.secao("Categorias da locadora", null, null),
                chipsCategorias, nota, mensagem);
        corpo.setPadding(new Insets(14, 18, 12, 18));

        VBox barra = new VBox(salvar);
        barra.setPadding(new Insets(10, 18, 16, 18));
        barra.setStyle("-fx-background-color: white; -fx-border-color: #E3E8E5 transparent transparent transparent;"
                + " -fx-border-width: 1 0 0 0;");

        VBox raiz = new VBox(topo, Layout.rolagem(corpo), barra,
                Layout.navInferior(navegador.usuario(), "g4", navegador));
        raiz.getStyleClass().add("tela");
        VBox.setVgrow(raiz.getChildren().get(1), Priority.ALWAYS);
        return raiz;
    }

    private void cadastrarCategoria() {
        javafx.scene.control.TextInputDialog nome = new javafx.scene.control.TextInputDialog();
        nome.setHeaderText("Nova categoria");
        nome.setContentText("Nome da categoria:");
        var nomeEscolhido = nome.showAndWait();
        if (nomeEscolhido.isEmpty() || nomeEscolhido.get().isBlank()) return;

        javafx.scene.control.TextInputDialog tarifa = new javafx.scene.control.TextInputDialog("150,00");
        tarifa.setHeaderText("Tarifa base");
        tarifa.setContentText("Valor da diária (R$):");
        var tarifaEscolhida = tarifa.showAndWait();
        double valor;
        try {
            valor = Double.parseDouble(tarifaEscolhida.orElse("0").replace(",", "."));
        } catch (NumberFormatException ex) {
            valor = 0;
        }
        servico.cadastrarCategoria(nomeEscolhido.get().trim(), valor);
        navegador.ir("g4");
    }

    private List<Integer> anos() {
        int atual = java.time.LocalDate.now().getYear();
        List<Integer> lista = new ArrayList<>();
        for (int ano = atual + 1; ano >= atual - 12; ano--) lista.add(ano);
        return lista;
    }

    private void mostrar(String texto) {
        mensagem.setText(texto);
        mensagem.setVisible(true);
        mensagem.setManaged(true);
    }

    private static class RetiradaViewAlerta {
        static void info(String titulo, String mensagem) {
            javafx.scene.control.Alert alerta = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.INFORMATION, mensagem);
            alerta.setHeaderText(titulo);
            alerta.showAndWait();
        }
    }
}
