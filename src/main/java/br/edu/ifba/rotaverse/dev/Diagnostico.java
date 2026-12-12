package br.edu.ifba.rotaverse.dev;

import br.edu.ifba.rotaverse.dao.LocalStorage;
import br.edu.ifba.rotaverse.model.CategoriaVeiculo;
import br.edu.ifba.rotaverse.model.Contrato;
import br.edu.ifba.rotaverse.model.Reserva;
import br.edu.ifba.rotaverse.model.Usuario;
import br.edu.ifba.rotaverse.model.Veiculo;

/** Diagnóstico do armazenamento local JSON */
public final class Diagnostico {

    private Diagnostico() { }

    public static void main(String[] args) {
        System.out.println("=== Diagnóstico do armazenamento local ===");
        System.out.println();

        LocalStorage.inicializar();
        LocalStorage.carregarSeedSeVazio();

        System.out.println("Diretório de dados: " + LocalStorage.class.getProtectionDomain().getCodeSource().getLocation().getPath());
        System.out.println();

        long usuarios = LocalStorage.contar(Usuario.class);
        long veiculos = LocalStorage.contar(Veiculo.class);
        long categorias = LocalStorage.contar(CategoriaVeiculo.class);
        long reservas = LocalStorage.contar(Reserva.class);
        long contratos = LocalStorage.contar(Contrato.class);

        System.out.println("Contagem de registros:");
        System.out.println("  usuarios: " + usuarios);
        System.out.println("  veiculos: " + veiculos);
        System.out.println("  categorias: " + categorias);
        System.out.println("  reservas: " + reservas);
        System.out.println("  contratos: " + contratos);

        System.out.println();
        System.out.println("=== Armazenamento local pronto ===");
    }
}
