package br.edu.ifba.rotaverse.dev;

import br.edu.ifba.rotaverse.App;
import br.edu.ifba.rotaverse.model.Perfil;
import br.edu.ifba.rotaverse.model.Usuario;
import javafx.application.Platform;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/** Captura de telas para conferência */
public final class Captura {

    private static App app;

    public static void main(String[] args) throws Exception {
        CountDownLatch pronto = new CountDownLatch(1);
        Platform.startup(() -> {
            try {
                app = new App();
                Stage stage = new Stage();
                app.start(stage);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                pronto.countDown();
            }
        });
        pronto.await();
        new File("preview").mkdirs();

        capturar("00-login", null);

        Usuario cliente = app.getServico().autenticar(Perfil.CLIENTE, "marina.duarte@email.com", "123456");
        entrar(cliente);
        Map<String, String> rotasCliente = new LinkedHashMap<>();
        rotasCliente.put("01-c2-inicio", "c2");
        rotasCliente.put("02-c3-disponiveis", "c3");
        rotasCliente.put("03-c5-nova-reserva", "c5");
        rotasCliente.put("04-c8-minhas-reservas", "c8");
        rotasCliente.put("05-c9-historico", "c9");
        for (var e : rotasCliente.entrySet()) capturar(e.getKey(), e.getValue());
        capturar("06-c4-detalhe", "c4");
        capturar("07-c7-fila", "c7");
        capturar("08-perfil", "perfil");

        // C6 · comprovante: cria uma reserva real e abre a tela
        var servico = app.getServico();
        var ctx = app.getContexto();
        var veiculo = servico.disponiveisNoPeriodo(null, ctx.getInicio(), ctx.getFim()).stream()
                .findFirst().orElse(null);
        if (veiculo != null) {
            var reserva = servico.solicitarReservaPorVeiculo(cliente.getId(), veiculo.getId(),
                    ctx.getInicio(), ctx.getFim());
            ctx.setReservaSelecionada(reserva);
            capturar("09-c6-confirmada", "c6");
        }

        Usuario atendente = app.getServico().autenticar(Perfil.ATENDENTE, "atendente@rotaverse.com", "123456");
        entrar(atendente);
        capturar("10-a1-painel", "a1");
        capturar("11-a2-retirada", "a2");
        capturar("12-a3-devolucao", "a3");
        capturar("13-a4-cancelamentos", "a4");

        Usuario gestao = app.getServico().autenticar(Perfil.GESTAO, "gestao@rotaverse.com", "123456");
        entrar(gestao);
        capturar("20-g1-gestao", "g1");
        capturar("21-g2-relatorios", "g2");
        capturar("22-g3-frota", "g3");
        capturar("23-g4-cadastro", "g4");

        Platform.exit();
        System.exit(0);
    }

    private static void entrar(Usuario usuario) throws Exception {
        CountDownLatch feito = new CountDownLatch(1);
        Platform.runLater(() -> {
            app.entrar(usuario);
            feito.countDown();
        });
        feito.await();
    }

    private static void capturar(String nome, String rota) throws Exception {
        CountDownLatch feito = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                if (rota != null) app.ir(rota);
                app.getTelefone().applyCss();
                app.getTelefone().layout();
                var imagem = app.getTelefone().snapshot(null, null);
                int w = (int) imagem.getWidth();
                int h = (int) imagem.getHeight();
                BufferedImage buffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                var leitor = imagem.getPixelReader();
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        buffer.setRGB(x, y, leitor.getArgb(x, y));
                    }
                }
                ImageIO.write(buffer, "png", new File("preview/" + nome + ".png"));
                System.out.println("capturado: preview/" + nome + ".png");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                feito.countDown();
            }
        });
        feito.await();
        Thread.sleep(120);
    }
}
