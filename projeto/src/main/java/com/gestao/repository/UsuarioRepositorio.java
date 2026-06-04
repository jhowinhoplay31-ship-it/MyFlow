package com.gestao.repository;

import com.gestao.model.Usuario;

import java.util.Optional;

public class UsuarioRepositorio extends RepositorioBase<Usuario> {

    public Optional<Usuario> buscarPorLogin(String login) {
        return dados.values().stream()
                .filter(u -> u.getLogin().equalsIgnoreCase(login))
                .findFirst();
    }

    public Optional<Usuario> buscarPorCpf(String cpf) {
        return dados.values().stream()
                .filter(u -> u.getCpf().equals(cpf))
                .findFirst();
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        return dados.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }
}
