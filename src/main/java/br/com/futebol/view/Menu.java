package br.com.futebol.view;

import br.com.futebol.repository.RepositoryException;

/** Menu principal: só escolhe qual submenu abrir. */
public class Menu {

    private final Console console = new Console();
    private final Submenu times = new MenuTimes(console);
    private final Submenu jogadores = new MenuJogadores(console);
    private final Submenu partidas = new MenuPartidas(console);
    private final Submenu relatorios = new MenuRelatorios(console);

    public void iniciar() {
        int opcao;
        do {
            System.out.println("\n========== CRUD FUTEBOL ==========");
            System.out.println("1 - Times");
            System.out.println("2 - Jogadores");
            System.out.println("3 - Partidas");
            System.out.println("4 - Relatórios");
            System.out.println("0 - Sair");
            opcao = console.lerInt("Opção");
            try {
                switch (opcao) {
                    case 1 -> times.abrir();
                    case 2 -> jogadores.abrir();
                    case 3 -> partidas.abrir();
                    case 4 -> relatorios.abrir();
                    case 0 -> System.out.println("Até mais!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (RepositoryException e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        } while (opcao != 0);
    }
}
