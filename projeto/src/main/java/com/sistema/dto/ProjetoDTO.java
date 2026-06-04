package com.sistema.dto;

import com.sistema.enums.StatusProjeto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ProjetoDTO {

    // DTO do projeto. O front-end envia estes campos para cadastrar ou atualizar.
    private Long id;

    @NotBlank(message = "Nome do projeto e obrigatorio")
    private String nome;

    private String descricao;

    @NotNull(message = "Data de inicio e obrigatoria")
    private LocalDate dataInicio;

    private LocalDate dataTerminoPrevista;

    private StatusProjeto status;

    @NotNull(message = "ID do gerente e obrigatorio")
    private Long gerenteId;

    // Para retorno (leitura)
    private String gerenteNome;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataTerminoPrevista() { return dataTerminoPrevista; }
    public void setDataTerminoPrevista(LocalDate dataTerminoPrevista) { this.dataTerminoPrevista = dataTerminoPrevista; }
    public StatusProjeto getStatus() { return status; }
    public void setStatus(StatusProjeto status) { this.status = status; }
    public Long getGerenteId() { return gerenteId; }
    public void setGerenteId(Long gerenteId) { this.gerenteId = gerenteId; }
    public String getGerenteNome() { return gerenteNome; }
    public void setGerenteNome(String gerenteNome) { this.gerenteNome = gerenteNome; }
}
