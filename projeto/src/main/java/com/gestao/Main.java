package com.gestao;

import com.gestao.ui.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        AplicacaoContexto contexto = new AplicacaoContexto();
        new MenuPrincipal(contexto).iniciar();
    }
}
