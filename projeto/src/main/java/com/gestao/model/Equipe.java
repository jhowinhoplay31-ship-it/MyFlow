package com.gestao.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Equipe {
    private Long id;
    private String nome;
    private String descricao;
    private final List<Long> membroIds = new ArrayList<>();

    public Equipe() {
    }

    public Equipe(Long id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public List<Long> getMembroIds() {
        return membroIds;
    }

    public void adicionarMembro(Long usuarioId) {
        if (!membroIds.contains(usuarioId)) {
            membroIds.add(usuarioId);
        }
    }

    public void removerMembro(Long usuarioId) {
        membroIds.remove(usuarioId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Equipe equipe = (Equipe) o;
        return Objects.equals(id, equipe.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | Membros: %d",
                id, nome, descricao, membroIds.size());
    }
}
