package com.sistema.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class EquipeDTO {

    // DTO da equipe. Para cadastrar, usamos IDs. Para mostrar na tela, usamos nomes.
    private Long id;

    @NotBlank(message = "Nome da equipe e obrigatorio")
    private String nome;

    private String descricao;

    private List<Long> membroIds;
    private List<Long> projetoIds;

    // Para retorno (leitura)
    private List<String> membroNomes;
    private List<String> projetoNomes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public List<Long> getMembroIds() { return membroIds; }
    public void setMembroIds(List<Long> membroIds) { this.membroIds = membroIds; }
    public List<Long> getProjetoIds() { return projetoIds; }
    public void setProjetoIds(List<Long> projetoIds) { this.projetoIds = projetoIds; }
    public List<String> getMembroNomes() { return membroNomes; }
    public void setMembroNomes(List<String> membroNomes) { this.membroNomes = membroNomes; }
    public List<String> getProjetoNomes() { return projetoNomes; }
    public void setProjetoNomes(List<String> projetoNomes) { this.projetoNomes = projetoNomes; }
}
