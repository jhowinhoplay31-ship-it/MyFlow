package com.gestao.ui;

import com.gestao.enums.StatusTarefa;
import com.gestao.exception.NegocioException;
import com.gestao.model.Tarefa;
import com.gestao.service.ProjetoService;
import com.gestao.service.TarefaService;
import com.gestao.service.UsuarioService;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuTarefa {
    private final TarefaService tarefaService;
    private final ProjetoService projetoService;
    private final UsuarioService usuarioService;

    public MenuTarefa(TarefaService tarefaService, ProjetoService projetoService,
                      UsuarioService usuarioService) {
        this.tarefaService = tarefaService;
        this.projetoService = projetoService;
        this.usuarioService = usuarioService;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("GESTÃO DE TAREFAS");
            System.out.println("1 - Cadastrar tarefa");
            System.out.println("2 - Listar tarefas");
            System.out.println("3 - Listar por projeto");
            System.out.println("4 - Buscar por ID");
            System.out.println("5 - Atualizar tarefa");
            System.out.println("6 - Remover tarefa");
            System.out.println("0 - Voltar");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> listarPorProjeto();
                    case 4 -> buscar();
                    case 5 -> atualizar();
                    case 6 -> remover();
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
        projetoService.listarTodos().forEach(System.out::println);
        long projetoId = lerLong("ID do projeto: ");
        usuarioService.listarTodos().forEach(System.out::println);
        String titulo = lerTexto("Título: ");
        String descricao = lerTexto("Descrição: ");
        var prazo = lerData("Prazo");
        StatusTarefa status = selecionarStatus();
        long responsavelId = lerLong("ID do responsável: ");

        Tarefa tarefa = tarefaService.cadastrar(titulo, descricao, prazo, status, projetoId, responsavelId);
        exibirSucesso("Tarefa cadastrada com ID " + tarefa.getId());
    }

    private void listar() {
        var tarefas = tarefaService.listarTodos();
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa cadastrada.");
            return;
        }
        tarefas.forEach(System.out::println);
    }

    private void listarPorProjeto() {
        long projetoId = lerLong("ID do projeto: ");
        var tarefas = tarefaService.listarPorProjeto(projetoId);
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa neste projeto.");
            return;
        }
        tarefas.forEach(System.out::println);
    }

    private void buscar() {
        long id = lerLong("ID da tarefa: ");
        System.out.println(tarefaService.buscarPorId(id));
    }

    private void atualizar() {
        long id = lerLong("ID da tarefa: ");
        projetoService.listarTodos().forEach(System.out::println);
        long projetoId = lerLong("ID do projeto: ");
        String titulo = lerTexto("Título: ");
        String descricao = lerTexto("Descrição: ");
        var prazo = lerData("Prazo");
        StatusTarefa status = selecionarStatus();
        long responsavelId = lerLong("ID do responsável: ");

        tarefaService.atualizar(id, titulo, descricao, prazo, status, projetoId, responsavelId);
        exibirSucesso("Tarefa atualizada.");
    }

    private void remover() {
        long id = lerLong("ID da tarefa: ");
        tarefaService.remover(id);
        exibirSucesso("Tarefa removida.");
    }

    private StatusTarefa selecionarStatus() {
        System.out.println("Status: 1-Pendente | 2-Em andamento | 3-Concluída | 4-Cancelada");
        return switch (lerInt("Status: ")) {
            case 1 -> StatusTarefa.PENDENTE;
            case 2 -> StatusTarefa.EM_ANDAMENTO;
            case 3 -> StatusTarefa.CONCLUIDA;
            case 4 -> StatusTarefa.CANCELADA;
            default -> throw new NegocioException("Status inválido.");
        };
    }
}
