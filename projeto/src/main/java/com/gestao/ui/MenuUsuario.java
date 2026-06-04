package com.gestao.ui;

import com.gestao.enums.PerfilAcesso;
import com.gestao.exception.NegocioException;
import com.gestao.model.Usuario;
import com.gestao.service.UsuarioService;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuUsuario {
    private final UsuarioService service;

    public MenuUsuario(UsuarioService service) {
        this.service = service;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("GESTÃO DE USUÁRIOS");
            System.out.println("1 - Cadastrar usuário");
            System.out.println("2 - Listar usuários");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar usuário");
            System.out.println("5 - Remover usuário");
            System.out.println("0 - Voltar");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> remover();
                    case 0 -> continuar = false;
                    default -> exibirErro("Opção inválida.");
                }
            } catch (NegocioException e) {
                exibirErro(e.getMessage());
            }
            if (continuar && opcao != 0) {
                pausar();
            }
        }
    }

    private void cadastrar() {
        String nome = lerTexto("Nome completo: ");
        String cpf = lerTexto("CPF: ");
        String email = lerTexto("E-mail: ");
        String cargo = lerTexto("Cargo: ");
        String login = lerTexto("Login: ");
        String senha = lerTexto("Senha: ");
        PerfilAcesso perfil = selecionarPerfil();

        Usuario usuario = service.cadastrar(nome, cpf, email, cargo, login, senha, perfil);
        exibirSucesso("Usuário cadastrado com ID " + usuario.getId());
    }

    private void listar() {
        var usuarios = service.listarTodos();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        usuarios.forEach(System.out::println);
    }

    private void buscar() {
        long id = lerLong("ID do usuário: ");
        System.out.println(service.buscarPorId(id));
    }

    private void atualizar() {
        long id = lerLong("ID do usuário: ");
        String nome = lerTexto("Nome completo: ");
        String cpf = lerTexto("CPF: ");
        String email = lerTexto("E-mail: ");
        String cargo = lerTexto("Cargo: ");
        String login = lerTexto("Login: ");
        String senha = lerTexto("Nova senha (vazio para manter): ");
        PerfilAcesso perfil = selecionarPerfil();

        service.atualizar(id, nome, cpf, email, cargo, login, senha, perfil);
        exibirSucesso("Usuário atualizado.");
    }

    private void remover() {
        long id = lerLong("ID do usuário: ");
        service.remover(id);
        exibirSucesso("Usuário removido.");
    }

    private PerfilAcesso selecionarPerfil() {
        System.out.println("Perfis: 1-Administrador | 2-Gerente | 3-Colaborador");
        int opcao = lerInt("Perfil: ");
        return switch (opcao) {
            case 1 -> PerfilAcesso.ADMINISTRADOR;
            case 2 -> PerfilAcesso.GERENTE;
            case 3 -> PerfilAcesso.COLABORADOR;
            default -> throw new NegocioException("Perfil inválido.");
        };
    }
}
