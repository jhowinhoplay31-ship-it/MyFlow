package com.gestao.service;

import com.gestao.enums.PerfilAcesso;
import com.gestao.enums.StatusProjeto;
import com.gestao.enums.StatusTarefa;
import com.gestao.model.Equipe;
import com.gestao.model.Projeto;
import com.gestao.model.Tarefa;
import com.gestao.model.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioService {
    private final UsuarioService usuarioService;
    private final ProjetoService projetoService;
    private final EquipeService equipeService;
    private final TarefaService tarefaService;

    public RelatorioService(UsuarioService usuarioService, ProjetoService projetoService,
                            EquipeService equipeService, TarefaService tarefaService) {
        this.usuarioService = usuarioService;
        this.projetoService = projetoService;
        this.equipeService = equipeService;
        this.tarefaService = tarefaService;
    }

    public String gerarRelatorioGeral() {
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(70)).append("\n");
        sb.append("RELATÓRIO GERAL DE ACOMPANHAMENTO\n");
        sb.append("Data de geração: ").append(LocalDate.now()).append("\n");
        sb.append("=".repeat(70)).append("\n\n");

        sb.append(secaoUsuarios());
        sb.append(secaoProjetos());
        sb.append(secaoEquipes());
        sb.append(secaoTarefas());
        sb.append(secaoResumoExecutivo());

        return sb.toString();
    }

    public String gerarRelatorioProjeto(Long projetoId) {
        Projeto projeto = projetoService.buscarPorId(projetoId);
        Usuario gerente = usuarioService.buscarPorId(projeto.getGerenteId());
        List<Tarefa> tarefas = tarefaService.listarPorProjeto(projetoId);

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(70)).append("\n");
        sb.append("RELATÓRIO DO PROJETO: ").append(projeto.getNome()).append("\n");
        sb.append("=".repeat(70)).append("\n");
        sb.append("Descrição: ").append(projeto.getDescricao()).append("\n");
        sb.append("Status: ").append(projeto.getStatus()).append("\n");
        sb.append("Período: ").append(projeto.getDataInicio())
                .append(" até ").append(projeto.getPrevisaoTermino()).append("\n");
        sb.append("Gerente: ").append(gerente.getNomeCompleto()).append("\n\n");

        sb.append("--- Equipes alocadas ---\n");
        if (projeto.getEquipeIds().isEmpty()) {
            sb.append("Nenhuma equipe alocada.\n");
        } else {
            for (Long equipeId : projeto.getEquipeIds()) {
                Equipe equipe = equipeService.buscarPorId(equipeId);
                sb.append("  • ").append(equipe.getNome())
                        .append(" (").append(equipe.getMembroIds().size()).append(" membros)\n");
            }
        }

        sb.append("\n--- Tarefas ---\n");
        if (tarefas.isEmpty()) {
            sb.append("Nenhuma tarefa cadastrada.\n");
        } else {
            Map<StatusTarefa, Long> porStatus = tarefas.stream()
                    .collect(Collectors.groupingBy(Tarefa::getStatus, Collectors.counting()));
            for (StatusTarefa status : StatusTarefa.values()) {
                long qtd = porStatus.getOrDefault(status, 0L);
                sb.append(String.format("  %s: %d%n", status, qtd));
            }
            sb.append("\nDetalhamento:\n");
            for (Tarefa tarefa : tarefas) {
                Usuario resp = usuarioService.buscarPorId(tarefa.getResponsavelId());
                sb.append(String.format("  [%d] %s | %s | Prazo: %s | Responsável: %s%n",
                        tarefa.getId(), tarefa.getTitulo(), tarefa.getStatus(),
                        tarefa.getPrazo(), resp.getNomeCompleto()));
            }
        }

        long concluidas = tarefas.stream().filter(t -> t.getStatus() == StatusTarefa.CONCLUIDA).count();
        double progresso = tarefas.isEmpty() ? 0 : (concluidas * 100.0 / tarefas.size());
        sb.append(String.format("%nProgresso estimado: %.1f%%%n", progresso));

        return sb.toString();
    }

    public String gerarRelatorioEquipe(Long equipeId) {
        Equipe equipe = equipeService.buscarPorId(equipeId);

        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(70)).append("\n");
        sb.append("RELATÓRIO DA EQUIPE: ").append(equipe.getNome()).append("\n");
        sb.append("=".repeat(70)).append("\n");
        sb.append("Descrição: ").append(equipe.getDescricao()).append("\n\n");

        sb.append("--- Membros ---\n");
        for (Long membroId : equipe.getMembroIds()) {
            Usuario membro = usuarioService.buscarPorId(membroId);
            sb.append(String.format("  • %s (%s - %s)%n",
                    membro.getNomeCompleto(), membro.getCargo(), membro.getPerfil()));
        }

        sb.append("\n--- Projetos em que atua ---\n");
        List<Projeto> projetos = projetoService.listarTodos().stream()
                .filter(p -> p.getEquipeIds().contains(equipeId))
                .toList();
        if (projetos.isEmpty()) {
            sb.append("  Nenhum projeto vinculado.\n");
        } else {
            for (Projeto projeto : projetos) {
                sb.append(String.format("  • %s [%s]%n", projeto.getNome(), projeto.getStatus()));
            }
        }

        return sb.toString();
    }

    private String secaoUsuarios() {
        List<Usuario> usuarios = usuarioService.listarTodos();
        StringBuilder sb = new StringBuilder("--- USUÁRIOS ---\n");
        sb.append("Total: ").append(usuarios.size()).append("\n");
        for (PerfilAcesso perfil : PerfilAcesso.values()) {
            long qtd = usuarios.stream().filter(u -> u.getPerfil() == perfil).count();
            sb.append(String.format("  %s: %d%n", perfil, qtd));
        }
        sb.append("\n");
        return sb.toString();
    }

    private String secaoProjetos() {
        List<Projeto> projetos = projetoService.listarTodos();
        StringBuilder sb = new StringBuilder("--- PROJETOS ---\n");
        sb.append("Total: ").append(projetos.size()).append("\n");
        for (StatusProjeto status : StatusProjeto.values()) {
            long qtd = projetos.stream().filter(p -> p.getStatus() == status).count();
            sb.append(String.format("  %s: %d%n", status, qtd));
        }
        sb.append("\n");
        return sb.toString();
    }

    private String secaoEquipes() {
        List<Equipe> equipes = equipeService.listarTodos();
        StringBuilder sb = new StringBuilder("--- EQUIPES ---\n");
        sb.append("Total: ").append(equipes.size()).append("\n");
        for (Equipe equipe : equipes) {
            long projetos = projetoService.listarTodos().stream()
                    .filter(p -> p.getEquipeIds().contains(equipe.getId()))
                    .count();
            sb.append(String.format("  %s: %d membros, %d projetos%n",
                    equipe.getNome(), equipe.getMembroIds().size(), projetos));
        }
        sb.append("\n");
        return sb.toString();
    }

    private String secaoTarefas() {
        List<Tarefa> tarefas = tarefaService.listarTodos();
        StringBuilder sb = new StringBuilder("--- TAREFAS ---\n");
        sb.append("Total: ").append(tarefas.size()).append("\n");
        for (StatusTarefa status : StatusTarefa.values()) {
            long qtd = tarefas.stream().filter(t -> t.getStatus() == status).count();
            sb.append(String.format("  %s: %d%n", status, qtd));
        }
        long atrasadas = tarefas.stream()
                .filter(t -> t.getPrazo() != null && t.getPrazo().isBefore(LocalDate.now()))
                .filter(t -> t.getStatus() != StatusTarefa.CONCLUIDA && t.getStatus() != StatusTarefa.CANCELADA)
                .count();
        sb.append("  Tarefas em atraso: ").append(atrasadas).append("\n\n");
        return sb.toString();
    }

    private String secaoResumoExecutivo() {
        List<Projeto> emAndamento = projetoService.listarPorStatus(StatusProjeto.EM_ANDAMENTO);
        StringBuilder sb = new StringBuilder("--- RESUMO EXECUTIVO ---\n");
        sb.append("Projetos em andamento: ").append(emAndamento.size()).append("\n");
        for (Projeto projeto : emAndamento) {
            List<Tarefa> tarefas = tarefaService.listarPorProjeto(projeto.getId());
            long pendentes = tarefas.stream()
                    .filter(t -> t.getStatus() == StatusTarefa.PENDENTE || t.getStatus() == StatusTarefa.EM_ANDAMENTO)
                    .count();
            sb.append(String.format("  • %s: %d tarefas ativas%n", projeto.getNome(), pendentes));
        }
        return sb.toString();
    }
}
