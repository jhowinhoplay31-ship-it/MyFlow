package com.gestao.ui;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public final class ConsoleUtil {
    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleUtil() {
    }

    public static Scanner scanner() {
        return SCANNER;
    }

    public static void limparTela() {
        System.out.print("\n".repeat(2));
    }

    public static void pausar() {
        System.out.print("\nPressione ENTER para continuar...");
        SCANNER.nextLine();
    }

    public static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return SCANNER.nextLine().trim();
    }

    public static long lerLong(String mensagem) {
        while (true) {
            try {
                return Long.parseLong(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Informe um número válido.");
            }
        }
    }

    public static int lerInt(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Informe um número válido.");
            }
        }
    }

    public static LocalDate lerData(String mensagem) {
        while (true) {
            String entrada = lerTexto(mensagem + " (AAAA-MM-DD): ");
            try {
                return LocalDate.parse(entrada);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
            }
        }
    }

    public static void exibirCabecalho(String titulo) {
        System.out.println("=".repeat(60));
        System.out.println(titulo);
        System.out.println("=".repeat(60));
    }

    public static void exibirErro(String mensagem) {
        System.out.println("\n[ERRO] " + mensagem);
    }

    public static void exibirSucesso(String mensagem) {
        System.out.println("\n[OK] " + mensagem);
    }
}
