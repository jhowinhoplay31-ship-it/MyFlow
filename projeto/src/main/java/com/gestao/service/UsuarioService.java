package com.gestao.service;

import com.gestao.enums.PerfilAcesso;
import com.gestao.exception.NegocioException;
import com.gestao.model.Usuario;
import com.gestao.repository.UsuarioRepositorio;
import com.gestao.util.ValidacaoUtil;

import java.util.List;
import java.util.Optional;

public class UsuarioService {
    private final UsuarioRepositorio repositorio;

    public UsuarioService(UsuarioRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario cadastrar(String nomeCompleto, String cpf, String email, String cargo,
                             String login, String senha, PerfilAcesso perfil) {
        String cpfFormatado = ValidacaoUtil.formatarCpf(cpf);

        if (!ValidacaoUtil.cpfValido(cpfFormatado)) {
            throw new NegocioException("CPF inválido.");
        }
        if (!ValidacaoUtil.emailValido(email)) {
            throw new NegocioException("E-mail inválido.");
        }
        if (login == null || login.isBlank()) {
            throw new NegocioException("Login é obrigatório.");
        }
        if (senha == null || senha.length() < 4) {
            throw new NegocioException("Senha deve ter no mínimo 4 caracteres.");
        }
        if (repositorio.buscarPorCpf(cpfFormatado).isPresent()) {
            throw new NegocioException("CPF já cadastrado.");
        }
        if (repositorio.buscarPorEmail(email).isPresent()) {
            throw new NegocioException("E-mail já cadastrado.");
        }
        if (repositorio.buscarPorLogin(login).isPresent()) {
            throw new NegocioException("Login já cadastrado.");
        }

        long id = repositorio.proximoId();
        Usuario usuario = new Usuario(id, nomeCompleto, cpfFormatado, email, cargo, login, senha, perfil);
        return repositorio.salvar(usuario, id);
    }

    public Usuario atualizar(Long id, String nomeCompleto, String cpf, String email,
                             String cargo, String login, String senha, PerfilAcesso perfil) {
        Usuario usuario = buscarPorId(id);
        String cpfFormatado = ValidacaoUtil.formatarCpf(cpf);

        if (!ValidacaoUtil.cpfValido(cpfFormatado)) {
            throw new NegocioException("CPF inválido.");
        }
        if (!ValidacaoUtil.emailValido(email)) {
            throw new NegocioException("E-mail inválido.");
        }

        repositorio.buscarPorCpf(cpfFormatado)
                .filter(u -> !u.getId().equals(id))
                .ifPresent(u -> { throw new NegocioException("CPF já cadastrado."); });

        repositorio.buscarPorEmail(email)
                .filter(u -> !u.getId().equals(id))
                .ifPresent(u -> { throw new NegocioException("E-mail já cadastrado."); });

        repositorio.buscarPorLogin(login)
                .filter(u -> !u.getId().equals(id))
                .ifPresent(u -> { throw new NegocioException("Login já cadastrado."); });

        usuario.setNomeCompleto(nomeCompleto);
        usuario.setCpf(cpfFormatado);
        usuario.setEmail(email);
        usuario.setCargo(cargo);
        usuario.setLogin(login);
        if (senha != null && !senha.isBlank()) {
            usuario.setSenha(senha);
        }
        usuario.setPerfil(perfil);
        return repositorio.salvar(usuario, id);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repositorio.remover(id);
    }

    public Usuario buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Usuário não encontrado."));
    }

    public List<Usuario> listarTodos() {
        return repositorio.listarTodos();
    }

    public List<Usuario> listarPorPerfil(PerfilAcesso perfil) {
        return repositorio.listarTodos().stream()
                .filter(u -> u.getPerfil() == perfil)
                .toList();
    }

    public Optional<Usuario> autenticar(String login, String senha) {
        return repositorio.buscarPorLogin(login)
                .filter(u -> u.getSenha().equals(senha));
    }
}
