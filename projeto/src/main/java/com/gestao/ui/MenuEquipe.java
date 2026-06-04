package com.gestao.ui;

import com.gestao.exception.NegocioException;
import com.gestao.model.Equipe;
import com.gestao.service.EquipeService;
import com.gestao.service.UsuarioService;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuEquipe {
    private final EquipeService equipeService;
    private final UsuarioService usuarioService;

    public MenuEquipe(EquipeService equipeService, UsuarioService usuarioService) {
        this.equipeService = equipeService;
        this.usuarioService = usuarioService;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("GESTÃO DE EQUIPES");
            System.out.println("1 - Cadastrar equipe");
            System.out.println("2 - Listar equipes");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar equipe");
            System.out.println("5 - Remover equipe");
            System.out.println("6 - Adicionar membro");
            System.out.println("7 - Remover membro");
            System.out.println("0 - Voltar");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> remover();
                    case 6 -> adicionarMembro();
                    case 7 -> removerMembro();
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
        String nome = lerTexto("Nome da equipe: ");
        String descricao = lerTexto("Descrição: ");
        Equipe equipe = equipeService.cadastrar(nome, descricao);
        exibirSucesso("Equipe cadastrada com ID " + equipe.getId());
    }

    private void listar() {
        var equipes = equipeService.listarTodos();
        if (equipes.isEmpty()) {
            System.out.println("Nenhuma equipe cadastrada.");
            return;
        }
        equipes.forEach(System.out::println);
    }

    private void buscar() {
        long id = lerLong("ID da equipe: ");
        Equipe equipe = equipeService.buscarPorId(id);
        System.out.println(equipe);
        System.out.println("Membros:");
        for (Long membroId : equipe.getMembroIds()) {
            System.out.println("  - " + usuarioService.buscarPorId(membroId));
        }
    }

    private void atualizar() {
        long id = lerLong("ID da equipe: ");
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        equipeService.atualizar(id, nome, descricao);
        exibirSucesso("Equipe atualizada.");
    }

    private void remover() {
        long id = lerLong("ID da equipe: ");
        equipeService.remover(id);
        exibirSucesso("Equipe removida.");
    }

    private void adicionarMembro() {
        long equipeId = lerLong("ID da equipe: ");
        usuarioService.listarTodos().forEach(System.out::println);
        long usuarioId = lerLong("ID do usuário: ");
        equipeService.adicionarMembro(equipeId, usuarioId);
        exibirSucesso("Membro adicionado à equipe.");
    }

    private void removerMembro() {
        long equipeId = lerLong("ID da equipe: ");
        long usuarioId = lerLong("ID do usuário: ");
        equipeService.removerMembro(equipeId, usuarioId);
        exibirSucesso("Membro removido da equipe.");
    }
}
