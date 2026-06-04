package com.gestao.ui;

import com.gestao.enums.StatusProjeto;
import com.gestao.exception.NegocioException;
import com.gestao.model.Projeto;
import com.gestao.service.EquipeService;
import com.gestao.service.ProjetoService;
import com.gestao.service.UsuarioService;

import static com.gestao.ui.ConsoleUtil.*;

public class MenuProjeto {
    private final ProjetoService projetoService;
    private final UsuarioService usuarioService;
    private final EquipeService equipeService;

    public MenuProjeto(ProjetoService projetoService, UsuarioService usuarioService,
                       EquipeService equipeService) {
        this.projetoService = projetoService;
        this.usuarioService = usuarioService;
        this.equipeService = equipeService;
    }

    public void executar() {
        boolean continuar = true;
        while (continuar) {
            limparTela();
            exibirCabecalho("GESTÃO DE PROJETOS");
            System.out.println("1 - Cadastrar projeto");
            System.out.println("2 - Listar projetos");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar projeto");
            System.out.println("5 - Remover projeto");
            System.out.println("6 - Alocar equipe no projeto");
            System.out.println("7 - Remover equipe do projeto");
            System.out.println("0 - Voltar");
            int opcao = lerInt("Opção: ");

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscar();
                    case 4 -> atualizar();
                    case 5 -> remover();
                    case 6 -> alocarEquipe();
                    case 7 -> removerEquipe();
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
        listarGerentes();
        String nome = lerTexto("Nome do projeto: ");
        String descricao = lerTexto("Descrição: ");
        var inicio = lerData("Data de início");
        var previsao = lerData("Previsão de término");
        StatusProjeto status = selecionarStatus();
        long gerenteId = lerLong("ID do gerente: ");

        Projeto projeto = projetoService.cadastrar(nome, descricao, inicio, previsao, status, gerenteId);
        exibirSucesso("Projeto cadastrado com ID " + projeto.getId());
    }

    private void listar() {
        var projetos = projetoService.listarTodos();
        if (projetos.isEmpty()) {
            System.out.println("Nenhum projeto cadastrado.");
            return;
        }
        for (Projeto p : projetos) {
            System.out.println(p);
            var gerente = usuarioService.buscarPorId(p.getGerenteId());
            System.out.println("   Gerente: " + gerente.getNomeCompleto());
        }
    }

    private void buscar() {
        long id = lerLong("ID do projeto: ");
        Projeto projeto = projetoService.buscarPorId(id);
        System.out.println(projeto);
        var gerente = usuarioService.buscarPorId(projeto.getGerenteId());
        System.out.println("Gerente: " + gerente.getNomeCompleto());
        System.out.println("Equipes alocadas: " + projeto.getEquipeIds());
    }

    private void atualizar() {
        long id = lerLong("ID do projeto: ");
        listarGerentes();
        String nome = lerTexto("Nome: ");
        String descricao = lerTexto("Descrição: ");
        var inicio = lerData("Data de início");
        var previsao = lerData("Previsão de término");
        StatusProjeto status = selecionarStatus();
        long gerenteId = lerLong("ID do gerente: ");

        projetoService.atualizar(id, nome, descricao, inicio, previsao, status, gerenteId);
        exibirSucesso("Projeto atualizado.");
    }

    private void remover() {
        long id = lerLong("ID do projeto: ");
        projetoService.remover(id);
        exibirSucesso("Projeto removido.");
    }

    private void alocarEquipe() {
        long projetoId = lerLong("ID do projeto: ");
        equipeService.listarTodos().forEach(System.out::println);
        long equipeId = lerLong("ID da equipe: ");
        equipeService.buscarPorId(equipeId);
        projetoService.alocarEquipe(projetoId, equipeId);
        exibirSucesso("Equipe alocada ao projeto.");
    }

    private void removerEquipe() {
        long projetoId = lerLong("ID do projeto: ");
        long equipeId = lerLong("ID da equipe: ");
        projetoService.removerEquipe(projetoId, equipeId);
        exibirSucesso("Equipe removida do projeto.");
    }

    private void listarGerentes() {
        System.out.println("--- Gerentes disponíveis ---");
        usuarioService.listarPorPerfil(com.gestao.enums.PerfilAcesso.GERENTE)
                .forEach(System.out::println);
    }

    private StatusProjeto selecionarStatus() {
        System.out.println("Status: 1-Planejado | 2-Em andamento | 3-Concluído | 4-Cancelado");
        return switch (lerInt("Status: ")) {
            case 1 -> StatusProjeto.PLANEJADO;
            case 2 -> StatusProjeto.EM_ANDAMENTO;
            case 3 -> StatusProjeto.CONCLUIDO;
            case 4 -> StatusProjeto.CANCELADO;
            default -> throw new NegocioException("Status inválido.");
        };
    }
}
