package com.gestao.repository;

import com.gestao.model.Tarefa;

import java.util.List;

public class TarefaRepositorio extends RepositorioBase<Tarefa> {

    public List<Tarefa> buscarPorProjeto(Long projetoId) {
        return dados.values().stream()
                .filter(t -> t.getProjetoId().equals(projetoId))
                .toList();
    }

    public List<Tarefa> buscarPorResponsavel(Long responsavelId) {
        return dados.values().stream()
                .filter(t -> t.getResponsavelId().equals(responsavelId))
                .toList();
    }
}
