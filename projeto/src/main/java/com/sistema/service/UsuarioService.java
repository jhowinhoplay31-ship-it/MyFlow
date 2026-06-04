package com.sistema.service;

import com.sistema.dto.UsuarioDTO;
import com.sistema.exception.RecursoNaoEncontradoException;
import com.sistema.exception.RegraDeNegocioException;
import com.sistema.model.Usuario;
import com.sistema.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    // Service e onde ficam as regras do sistema.
    // O repository abaixo conversa com o banco de dados.
    @Autowired
    private UsuarioRepository repository;

    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario nao encontrado com id: " + id));
    }

    public Usuario cadastrar(UsuarioDTO dto) {
        if (repository.existsByCpf(dto.getCpf())) {
            throw new RegraDeNegocioException("Ja existe um usuario com o CPF: " + dto.getCpf());
        }
        if (repository.existsByEmail(dto.getEmail())) {
            throw new RegraDeNegocioException("Ja existe um usuario com o email: " + dto.getEmail());
        }
        if (repository.existsByLogin(dto.getLogin())) {
            throw new RegraDeNegocioException("Ja existe um usuario com o login: " + dto.getLogin());
        }

        Usuario usuario = new Usuario(
            dto.getNomeCompleto(),
            dto.getCpf(),
            dto.getEmail(),
            dto.getCargo(),
            dto.getLogin(),
            dto.getSenha(), // Em producao: usar BCrypt aqui
            dto.getPerfil()
        );
        return repository.save(usuario);
    }

    public Usuario atualizar(Long id, UsuarioDTO dto) {
        Usuario usuario = buscarPorId(id);

        // Valida unicidade so se o valor mudou
        if (!usuario.getCpf().equals(dto.getCpf()) && repository.existsByCpf(dto.getCpf())) {
            throw new RegraDeNegocioException("Ja existe um usuario com o CPF: " + dto.getCpf());
        }
        if (!usuario.getEmail().equals(dto.getEmail()) && repository.existsByEmail(dto.getEmail())) {
            throw new RegraDeNegocioException("Ja existe um usuario com o email: " + dto.getEmail());
        }

        usuario.setNomeCompleto(dto.getNomeCompleto());
        usuario.setCpf(dto.getCpf());
        usuario.setEmail(dto.getEmail());
        usuario.setCargo(dto.getCargo());
        usuario.setPerfil(dto.getPerfil());
        return repository.save(usuario);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repository.deleteById(id);
    }
}
