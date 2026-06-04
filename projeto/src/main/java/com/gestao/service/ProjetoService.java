package com.gestao.service;

import com.gestao.enums.PerfilAcesso;
import com.gestao.enums.StatusProjeto;
import com.gestao.exception.NegocioException;
import com.gestao.model.Projeto;
import com.gestao.repository.ProjetoRepositorio;

import java.time.LocalDate;
import java.util.List;

public class ProjetoService {
    private final ProjetoRepositorio repositorio;
    private final UsuarioService usuarioService;

    public ProjetoService(ProjetoRepositorio repositorio, UsuarioService usuarioService) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
    }

    public Projeto cadastrar(String nome, String descricao, LocalDate dataInicio,
                             LocalDate previsaoTermino, StatusProjeto status, Long gerenteId) {
        validarDatas(dataInicio, previsaoTermino);
        validarGerente(gerenteId);

        long id = repositorio.proximoId();
        Projeto projeto = new Projeto(id, nome, descricao, dataInicio, previsaoTermino, status, gerenteId);
        return repositorio.salvar(projeto, id);
    }

    public Projeto atualizar(Long id, String nome, String descricao, LocalDate dataInicio,
                             LocalDate previsaoTermino, StatusProjeto status, Long gerenteId) {
        Projeto projeto = buscarPorId(id);
        validarDatas(dataInicio, previsaoTermino);
        validarGerente(gerenteId);

        projeto.setNome(nome);
        projeto.setDescricao(descricao);
        projeto.setDataInicio(dataInicio);
        projeto.setPrevisaoTermino(previsaoTermino);
        projeto.setStatus(status);
        projeto.setGerenteId(gerenteId);
        return repositorio.salvar(projeto, id);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repositorio.remover(id);
    }

    public Projeto buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Projeto não encontrado."));
    }

    public List<Projeto> listarTodos() {
        return repositorio.listarTodos();
    }

    public List<Projeto> listarPorStatus(StatusProjeto status) {
        return repositorio.listarTodos().stream()
                .filter(p -> p.getStatus() == status)
                .toList();
    }

    public List<Projeto> listarPorGerente(Long gerenteId) {
        return repositorio.listarTodos().stream()
                .filter(p -> p.getGerenteId().equals(gerenteId))
                .toList();
    }

    public void alocarEquipe(Long projetoId, Long equipeId) {
        Projeto projeto = buscarPorId(projetoId);
        projeto.adicionarEquipe(equipeId);
        repositorio.salvar(projeto, projetoId);
    }

    public void removerEquipe(Long projetoId, Long equipeId) {
        Projeto projeto = buscarPorId(projetoId);
        projeto.removerEquipe(equipeId);
        repositorio.salvar(projeto, projetoId);
    }

    private void validarGerente(Long gerenteId) {
        var gerente = usuarioService.buscarPorId(gerenteId);
        if (gerente.getPerfil() != PerfilAcesso.GERENTE) {
            throw new NegocioException("O responsável do projeto deve ter perfil de Gerente.");
        }
    }

    private void validarDatas(LocalDate inicio, LocalDate previsao) {
        if (inicio == null || previsao == null) {
            throw new NegocioException("Datas de início e previsão de término são obrigatórias.");
        }
        if (previsao.isBefore(inicio)) {
            throw new NegocioException("A previsão de término não pode ser anterior à data de início.");
        }
    }
}
