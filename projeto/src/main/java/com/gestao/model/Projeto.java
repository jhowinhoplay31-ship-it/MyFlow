package com.gestao.model;

import com.gestao.enums.StatusProjeto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Projeto {
    private Long id;
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate previsaoTermino;
    private StatusProjeto status;
    private Long gerenteId;
    private final List<Long> equipeIds = new ArrayList<>();

    public Projeto() {
    }

    public Projeto(Long id, String nome, String descricao, LocalDate dataInicio,
                   LocalDate previsaoTermino, StatusProjeto status, Long gerenteId) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.previsaoTermino = previsaoTermino;
        this.status = status;
        this.gerenteId = gerenteId;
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

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getPrevisaoTermino() {
        return previsaoTermino;
    }

    public void setPrevisaoTermino(LocalDate previsaoTermino) {
        this.previsaoTermino = previsaoTermino;
    }

    public StatusProjeto getStatus() {
        return status;
    }

    public void setStatus(StatusProjeto status) {
        this.status = status;
    }

    public Long getGerenteId() {
        return gerenteId;
    }

    public void setGerenteId(Long gerenteId) {
        this.gerenteId = gerenteId;
    }

    public List<Long> getEquipeIds() {
        return equipeIds;
    }

    public void adicionarEquipe(Long equipeId) {
        if (!equipeIds.contains(equipeId)) {
            equipeIds.add(equipeId);
        }
    }

    public void removerEquipe(Long equipeId) {
        equipeIds.remove(equipeId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Projeto projeto = (Projeto) o;
        return Objects.equals(id, projeto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | Status: %s | Início: %s | Previsão: %s | Gerente ID: %s | Equipes: %d",
                id, nome, status, dataInicio, previsaoTermino, gerenteId, equipeIds.size());
    }
}
