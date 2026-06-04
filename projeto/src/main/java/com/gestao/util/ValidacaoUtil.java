package com.gestao.util;

public final class ValidacaoUtil {

    private ValidacaoUtil() {
    }

    public static boolean cpfValido(String cpf) {
        if (cpf == null) {
            return false;
        }
        String numeros = cpf.replaceAll("\\D", "");
        if (numeros.length() != 11 || numeros.chars().distinct().count() == 1) {
            return false;
        }

        int digito1 = calcularDigitoCpf(numeros.substring(0, 9), 10);
        int digito2 = calcularDigitoCpf(numeros.substring(0, 9) + digito1, 11);
        return numeros.equals(numeros.substring(0, 9) + digito1 + digito2);
    }

    private static int calcularDigitoCpf(String base, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    public static boolean emailValido(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static String formatarCpf(String cpf) {
        String numeros = cpf.replaceAll("\\D", "");
        if (numeros.length() != 11) {
            return cpf;
        }
        return String.format("%s.%s.%s-%s",
                numeros.substring(0, 3),
                numeros.substring(3, 6),
                numeros.substring(6, 9),
                numeros.substring(9, 11));
    }
}
