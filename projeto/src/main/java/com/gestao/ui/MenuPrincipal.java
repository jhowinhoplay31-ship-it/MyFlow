package com.gestao.ui;

import com.gestao.AplicacaoContexto;
import com.gestao.exception.NegocioException;
import com.gestao.model.Usuario;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuPrincipal {
    private final AplicacaoContexto contexto;
    private Usuario usuarioLogado;

    public MenuPrincipal(AplicacaoContexto contexto) {
        this.contexto = contexto;
    }

    public void iniciar() {
        if (!realizarLogin()) {
            System.out.println("Encerrando aplicação.");
            return;
        }

        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("PLATAFORMA DE GESTÃO DE PROJETOS E FLUXOS DE TRABALHO");
            System.out.println("Usuário: " + usuarioLogado.getNomeCompleto()
                    + " | Perfil: " + usuarioLogado.getPerfil());
            System.out.println();
            System.out.println("1 - Usuários");
            System.out.println("2 - Projetos");
            System.out.println("3 - Equipes");
            System.out.println("4 - Tarefas");
            System.out.println("5 - Relatórios");
            System.out.println("0 - Sair");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> {
                        if (verificarAcessoAdmin()) {
                            new MenuUsuario(contexto.getUsuarioService()).executar();
                        }
                    }
                    case 2 -> new MenuProjeto(contexto.getProjetoService(), contexto.getUsuarioService(),
                            contexto.getEquipeService()).executar();
                    case 3 -> new MenuEquipe(contexto.getEquipeService(), contexto.getUsuarioService()).executar();
                    case 4 -> new MenuTarefa(contexto.getTarefaService(), contexto.getProjetoService(),
                            contexto.getUsuarioService()).executar();
                    case 5 -> new MenuRelatorio(contexto.getRelatorioService()).executar();
                    case 0 -> continuar = false;
                    default -> exibirErro("Opção inválida.");
                }
            } catch (NegocioException e) {
                exibirErro(e.getMessage());
                pausar();
            }
        }
        System.out.println("\nAté logo, " + usuarioLogado.getNomeCompleto() + "!");
    }

    private boolean realizarLogin() {
        exibirCabecalho("LOGIN");
        System.out.println("Dados de demonstração:");
        System.out.println("  admin / admin123  (Administrador)");
        System.out.println("  carlos / ger123   (Gerente)");
        System.out.println("  maria / col123    (Colaborador)");
        System.out.println();

        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            String login = lerTexto("Login: ");
            String senha = lerTexto("Senha: ");
            var opt = contexto.getUsuarioService().autenticar(login, senha);
            if (opt.isPresent()) {
                usuarioLogado = opt.get();
                exibirSucesso("Bem-vindo(a), " + usuarioLogado.getNomeCompleto() + "!");
                pausar();
                return true;
            }
            exibirErro("Login ou senha inválidos. Tentativa " + tentativa + "/3");
        }
        return false;
    }

    private boolean verificarAcessoAdmin() {
        if (usuarioLogado.getPerfil() != com.gestao.enums.PerfilAcesso.ADMINISTRADOR) {
            exibirErro("Apenas administradores podem gerenciar usuários.");
            pausar();
            return false;
        }
        return true;
    }
}
