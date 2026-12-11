package br.com.futebol.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Leitura do teclado. As versões com "atual" servem para a alteração:
 * se o usuário só apertar ENTER, mantém o valor que já existia.
 */
public class Console {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final Scanner scanner = new Scanner(System.in);

    public String lerTexto(String rotulo) {
        System.out.print(rotulo + ": ");
        return scanner.nextLine().trim();
    }

    public String lerTexto(String rotulo, String atual) {
        String valor = lerTexto(rotulo + " [" + (atual == null ? "vazio" : atual) + "]");
        return valor.isEmpty() ? atual : valor;
    }

    public int lerInt(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(rotulo));
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número válido.");
            }
        }
    }

    /** Número opcional: ENTER devolve o valor atual (pode ser null). */
    public Integer lerIntOpcional(String rotulo, Integer atual) {
        while (true) {
            String valor = lerTexto(rotulo + " [" + (atual == null ? "vazio" : atual) + "]");
            if (valor.isEmpty()) return atual;
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("  Digite um número válido.");
            }
        }
    }

    public LocalDate lerData(String rotulo) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(rotulo + " (dd/mm/aaaa)"), FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use dd/mm/aaaa.");
            }
        }
    }

    /** Data opcional: ENTER mantém a atual (pode ser null). */
    public LocalDate lerData(String rotulo, LocalDate atual) {
        while (true) {
            String texto = lerTexto(rotulo + " (dd/mm/aaaa) [" + (atual == null ? "vazio" : atual.format(FORMATO)) + "]");
            if (texto.isEmpty()) return atual;
            try {
                return LocalDate.parse(texto, FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Use dd/mm/aaaa.");
            }
        }
    }

    public boolean confirmar(String pergunta) {
        return lerTexto(pergunta + " (s/n)").equalsIgnoreCase("s");
    }
}
