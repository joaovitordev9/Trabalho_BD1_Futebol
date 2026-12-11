package br.com.futebol.view;

import br.com.futebol.model.Consulta;
import br.com.futebol.repository.RelatorioRepository;

import java.util.List;

public class MenuRelatorios extends Submenu {

    private final RelatorioRepository relatorioRepository = new RelatorioRepository();

    public MenuRelatorios(Console console) {
        super(console);
    }

    @Override
    public void abrir() {
        List<Consulta> consultas = relatorioRepository.listar();
        System.out.println("\n--- Relatórios ---");
        String categoria = "";
        for (Consulta c : consultas) {
            if (!c.getCategoria().equals(categoria)) {
                categoria = c.getCategoria();
                System.out.println("\n  " + categoria);
            }
            System.out.println("  " + c);
        }
        int escolha = console.lerInt("\nNúmero do relatório (0 volta)");
        for (Consulta c : consultas) {
            if (c.getNumero() == escolha) {
                System.out.println("\n" + c.getDescricao());
                imprimirTabela(executar(escolha));
            }
        }
    }

    private List<String[]> executar(int numero) {
        return switch (numero) {
            case 1 -> relatorioRepository.jogadoresComTime();
            case 2 -> relatorioRepository.partidasComPlacar();
            case 3 -> relatorioRepository.jogadoresEstrangeiros();
            case 4 -> relatorioRepository.jogadoresPorPosicao();
            case 5 -> relatorioRepository.golsPorCompeticao();
            case 6 -> relatorioRepository.timesComJogosEmCasa();
            case 7 -> relatorioRepository.idadeDosJogadores();
            case 8 -> relatorioRepository.partidasDe2025();
            case 9 -> relatorioRepository.proximasPartidas();
            case 10 -> relatorioRepository.jogadorMaisVelho();
            case 11 -> relatorioRepository.timesQueNuncaEnfrentaram();
            case 12 -> relatorioRepository.partidasAcimaDaMedia();
            default -> throw new IllegalArgumentException("Relatório " + numero + " não existe");
        };
    }

    /** Imprime uma tabela alinhada; a primeira linha é o cabeçalho. */
    private void imprimirTabela(List<String[]> tabela) {
        int colunas = tabela.get(0).length;
        int[] largura = new int[colunas];
        for (String[] linha : tabela) {
            for (int i = 0; i < colunas; i++) largura[i] = Math.max(largura[i], linha[i].length());
        }
        for (int l = 0; l < tabela.size(); l++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < colunas; i++) {
                sb.append(String.format("%-" + largura[i] + "s", tabela.get(l)[i])).append(" | ");
            }
            System.out.println(sb);
            if (l == 0) System.out.println("-".repeat(sb.length()));
        }
        if (tabela.size() == 1) System.out.println("(nenhum resultado)");
    }
}
