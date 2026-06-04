package com.gestao.service;

import com.gestao.exception.NegocioException;
import com.gestao.model.Equipe;
import com.gestao.repository.EquipeRepositorio;

import java.util.List;

public class EquipeService {
    private final EquipeRepositorio repositorio;
    private final UsuarioService usuarioService;

    public EquipeService(EquipeRepositorio repositorio, UsuarioService usuarioService) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
    }

    public Equipe cadastrar(String nome, String descricao) {
        if (nome == null || nome.isBlank()) {
            throw new NegocioException("Nome da equipe é obrigatório.");
        }

        long id = repositorio.proximoId();
        Equipe equipe = new Equipe(id, nome, descricao);
        return repositorio.salvar(equipe, id);
    }

    public Equipe atualizar(Long id, String nome, String descricao) {
        Equipe equipe = buscarPorId(id);
        equipe.setNome(nome);
        equipe.setDescricao(descricao);
        return repositorio.salvar(equipe, id);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repositorio.remover(id);
    }

    public Equipe buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Equipe não encontrada."));
    }

    public List<Equipe> listarTodos() {
        return repositorio.listarTodos();
    }

    public void adicionarMembro(Long equipeId, Long usuarioId) {
        Equipe equipe = buscarPorId(equipeId);
        usuarioService.buscarPorId(usuarioId);
        equipe.adicionarMembro(usuarioId);
        repositorio.salvar(equipe, equipeId);
    }

    public void removerMembro(Long equipeId, Long usuarioId) {
        Equipe equipe = buscarPorId(equipeId);
        equipe.removerMembro(usuarioId);
        repositorio.salvar(equipe, equipeId);
    }

    public List<Equipe> listarEquipesDoUsuario(Long usuarioId) {
        usuarioService.buscarPorId(usuarioId);
        return repositorio.listarTodos().stream()
                .filter(e -> e.getMembroIds().contains(usuarioId))
                .toList();
    }
}
