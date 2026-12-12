package br.edu.ifba.rotaverse.dev;

import br.edu.ifba.rotaverse.dao.LocalStorage;
import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.StatusReserva;
import br.edu.ifba.rotaverse.model.StatusVeiculo;
import br.edu.ifba.rotaverse.model.Veiculo;
import br.edu.ifba.rotaverse.service.LocadoraService;

import java.time.LocalDateTime;
import java.util.List;

/** Teste do fluxo do núcleo, sem interface */
public final class FluxoTeste {

    private static int falhas = 0;

    public static void main(String[] args) {
        System.out.println("=== RotaVerde · teste de fluxo (armazenamento local JSON) ===\n");
        LocalStorage.inicializar();
        LocalStorage.carregarSeedSeVazio();
        LocadoraService servico = new LocadoraService();
        servico.carregar();

        // 1. Estado inicial
        long frota = servico.getVeiculos().size();
        System.out.println("Frota: " + frota + " veículos | clientes: " + servico.getClientes().size()
                + " | contratos no histórico: " + servico.getHistorico().size());
        verificar("frota carregada", frota > 0);

        // 2. Fila FIFO de SUV já vem do banco
        Long suv = servico.getCategorias().stream()
                .filter(c -> c.getNome().equals("SUV")).findFirst().orElseThrow().getId();
        List<Reserva> filaInicial = servico.consultarFilaDaCategoria(suv);
        System.out.println("\n[FIFO] fila de SUV: " + filaInicial.size() + " solicitações");
        for (int i = 0; i < filaInicial.size(); i++) {
            Reserva r = filaInicial.get(i);
            System.out.println("   " + (i + 1) + "º " + r.getClienteNome()
                    + " (solicitou " + r.getOrdemSolicitacao() + ")");
        }
        verificar("fila FIFO ordenada por chegada", estaOrdenada(filaInicial));

        // 3. Fila de prioridade: menor diária, empate pela placa
        LocalDateTime inicio = LocalDateTime.now().plusDays(20).withHour(10).withMinute(0);
        LocalDateTime fim = inicio.plusDays(3);
        Veiculo escolhido = servico.associarVeiculoAutomaticamente(suv, inicio, fim);
        System.out.println("\n[PRIORIDADE] associação automática de SUV: "
                + (escolhido == null ? "nenhum" : escolhido.getPlaca() + " · R$ " + escolhido.getValorDiaria()));
        verificar("associação automática devolve veículo livre", escolhido != null);

        // 4. Reserva por categoria
        Reserva nova = servico.solicitarReservaPorCategoria(1L, suv, inicio, fim);
        System.out.println("\n[RESERVA] " + nova.getCodigo() + " → " + nova.getStatus()
                + " · veículo " + nova.getVeiculoPlaca());
        verificar("reserva por categoria confirmada ou na fila",
                nova.getStatus() == StatusReserva.CONFIRMADA || nova.getStatus() == StatusReserva.ESPERA);

        // 5. Conflito de período
        boolean conflito = nova.getVeiculoId() != null
                && servico.existeConflitoDePeriodo(nova.getVeiculoId(), inicio.plusHours(2), fim.minusHours(2));
        System.out.println("[CONFLITO] sobreposição detectada para o mesmo veículo: " + conflito);
        verificar("detecta conflito de período", conflito);

        // 6. Cancelamento promove o primeiro da fila
        Reserva primeiraDaFila = servico.consultarPrimeiraReservaDaFila(suv);
        if (primeiraDaFila != null) {
            var efeito = servico.cancelarReserva(primeiraDaFila.getId());
            System.out.println("\n[CANCELAMENTO] " + primeiraDaFila.getCodigo() + " cancelada");
            System.out.println("   mensagem: " + efeito.getMensagem());
            verificar("cancelamento relatado", efeito.getMensagem() != null);
        }

        // 7. Retirada
        List<Reserva> retiradas = servico.retiradasDoDia();
        Reserva paraRetirar = retiradas.isEmpty() ? null : retiradas.get(0);
        if (paraRetirar != null) {
            Contrato ct = servico.registrarRetirada(paraRetirar.getId(), "checklist de teste");
            System.out.println("\n[RETIRADA] contrato " + ct.getCodigo() + " aberto para "
                    + paraRetirar.getClienteNome() + " · veículo "
                    + servico.buscarVeiculoPorId(ct.getVeiculoId()).getStatus());
            verificar("veículo marcado como alugado",
                    servico.buscarVeiculoPorId(ct.getVeiculoId()).getStatus() == StatusVeiculo.ALUGADO);

            // 8. Devolução sem avaria → volta a disponível
            Contrato fechado = servico.registrarDevolucao(ct.getId(), 49000, "Cheio", false, 0,
                    "Vistoria sem avarias");
            System.out.println("[DEVOLUÇÃO] " + fechado.getCodigo() + " fechado em R$ "
                    + fechado.getValorTotal() + " (" + fechado.getDiarias() + " diárias)");
            verificar("contrato finalizado", fechado.isFinalizado());
            verificar("veículo liberado após devolução",
                    servico.buscarVeiculoPorId(ct.getVeiculoId()).getStatus() == StatusVeiculo.DISPONIVEL);
        }

        // 9. Devolução com avaria → manutenção e não promove fila
        List<Contrato> ativos = servico.contratosAtivos();
        if (!ativos.isEmpty()) {
            Contrato alvo = ativos.get(0);
            int filaAntes = servico.tamanhoDaFila(suv);
            Contrato fechado = servico.registrarDevolucao(alvo.getId(), 51000, "7/8", true, 350.0,
                    "Risco na porta direita D");
            Long categoriaDoVeiculo = servico.buscarVeiculoPorId(alvo.getVeiculoId()).getCategoriaId();
            System.out.println("\n[AVARIA] " + fechado.getCodigo() + " com avaria · total R$ "
                    + fechado.getValorTotal() + " · status do veículo "
                    + servico.buscarVeiculoPorId(alvo.getVeiculoId()).getStatus());
            verificar("avaria manda veículo para manutenção",
                    servico.buscarVeiculoPorId(alvo.getVeiculoId()).getStatus() == StatusVeiculo.MANUTENCAO);
            if (categoriaDoVeiculo != null && categoriaDoVeiculo.equals(suv)) {
                verificar("veículo em manutenção não promove a fila",
                        servico.tamanhoDaFila(suv) == filaAntes);
            }
        }

        // 10. Valor do contrato
        LocalDateTime t0 = LocalDateTime.of(2026, 9, 1, 10, 0);
        double v1 = LocadoraService.calcularValorTotal(t0, t0.plusHours(30), 100);
        double v2 = LocadoraService.calcularValorTotal(t0, t0.plusHours(48), 100);
        System.out.println("\n[VALOR] 30h a R$100/dia = " + v1 + " · 48h = " + v2);
        verificar("30 horas cobram 2 diárias", v1 == 200.0);
        verificar("48 horas cobram 2 diárias", v2 == 200.0);

        // 11. Rankings
        System.out.println("\n[RANKING] veículos mais utilizados:");
        servico.identificarVeiculosMaisUtilizados().forEach(i ->
                System.out.println("   " + i.getTitulo() + " (" + i.getSubtitulo() + ") → "
                        + i.getQuantidade() + " locações"));
        System.out.println("[RANKING] clientes com mais locações:");
        servico.identificarClientesComMaisLocacoes().forEach(i ->
                System.out.println("   " + i.getTitulo() + " → " + i.getQuantidade() + " locações"));
        verificar("ranking de veículos preenchido", !servico.identificarVeiculosMaisUtilizados().isEmpty());
        fim();
    }

    private static boolean estaOrdenada(List<Reserva> fila) {
        for (int i = 1; i < fila.size(); i++) {
            if (fila.get(i - 1).getOrdemSolicitacao().isAfter(fila.get(i).getOrdemSolicitacao())) return false;
        }
        return true;
    }

    private static void verificar(String descricao, boolean condicao) {
        System.out.println((condicao ? "   [OK] " : "   [FALHOU] ") + descricao);
        if (!condicao) falhas++;
    }

    private static void fim() {
        System.out.println("\n=== " + (falhas == 0 ? "Todos os fluxos passaram" : falhas + " verificação(ões) falharam")
                + " ===");
        System.exit(falhas == 0 ? 0 : 1);
    }
}
