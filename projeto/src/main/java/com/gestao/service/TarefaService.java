package com.gestao.service;

import com.gestao.enums.StatusTarefa;
import com.gestao.exception.NegocioException;
import com.gestao.model.Tarefa;
import com.gestao.repository.TarefaRepositorio;

import java.time.LocalDate;
import java.util.List;

public class TarefaService {
    private final TarefaRepositorio repositorio;
    private final ProjetoService projetoService;
    private final UsuarioService usuarioService;

    public TarefaService(TarefaRepositorio repositorio, ProjetoService projetoService,
                         UsuarioService usuarioService) {
        this.repositorio = repositorio;
        this.projetoService = projetoService;
        this.usuarioService = usuarioService;
    }

    public Tarefa cadastrar(String titulo, String descricao, LocalDate prazo,
                            StatusTarefa status, Long projetoId, Long responsavelId) {
        projetoService.buscarPorId(projetoId);
        usuarioService.buscarPorId(responsavelId);

        long id = repositorio.proximoId();
        Tarefa tarefa = new Tarefa(id, titulo, descricao, prazo, status, projetoId, responsavelId);
        return repositorio.salvar(tarefa, id);
    }

    public Tarefa atualizar(Long id, String titulo, String descricao, LocalDate prazo,
                            StatusTarefa status, Long projetoId, Long responsavelId) {
        Tarefa tarefa = buscarPorId(id);
        projetoService.buscarPorId(projetoId);
        usuarioService.buscarPorId(responsavelId);

        tarefa.setTitulo(titulo);
        tarefa.setDescricao(descricao);
        tarefa.setPrazo(prazo);
        tarefa.setStatus(status);
        tarefa.setProjetoId(projetoId);
        tarefa.setResponsavelId(responsavelId);
        return repositorio.salvar(tarefa, id);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repositorio.remover(id);
    }

    public Tarefa buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Tarefa não encontrada."));
    }

    public List<Tarefa> listarTodos() {
        return repositorio.listarTodos();
    }

    public List<Tarefa> listarPorProjeto(Long projetoId) {
        projetoService.buscarPorId(projetoId);
        return repositorio.buscarPorProjeto(projetoId);
    }

    public List<Tarefa> listarPorResponsavel(Long responsavelId) {
        usuarioService.buscarPorId(responsavelId);
        return repositorio.buscarPorResponsavel(responsavelId);
    }
}
