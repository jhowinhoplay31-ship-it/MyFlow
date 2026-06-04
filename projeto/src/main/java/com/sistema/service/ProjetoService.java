package com.sistema.service;

import com.sistema.dto.ProjetoDTO;
import com.sistema.enums.PerfilUsuario;
import com.sistema.enums.StatusProjeto;
import com.sistema.exception.RecursoNaoEncontradoException;
import com.sistema.exception.RegraDeNegocioException;
import com.sistema.model.Projeto;
import com.sistema.model.Usuario;
import com.sistema.repository.ProjetoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjetoService {

    // Esta classe cuida das regras de projetos.
    // Por exemplo: um projeto precisa ter um gerente valido.
    @Autowired
    private ProjetoRepository repository;

    @Autowired
    private UsuarioService usuarioService;

    public List<Projeto> listarTodos() {
        return repository.findAll();
    }

    public Projeto buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Projeto nao encontrado com id: " + id));
    }

    public Projeto cadastrar(ProjetoDTO dto) {
        Usuario gerente = usuarioService.buscarPorId(dto.getGerenteId());

        if (gerente.getPerfil() != PerfilUsuario.GERENTE && gerente.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new RegraDeNegocioException(
                "O usuario '" + gerente.getNomeCompleto() + "' nao tem perfil de GERENTE ou ADMINISTRADOR"
            );
        }

        Projeto projeto = new Projeto(
            dto.getNome(),
            dto.getDescricao(),
            dto.getDataInicio(),
            dto.getDataTerminoPrevista(),
            gerente
        );
        return repository.save(projeto);
    }

    public Projeto alterarStatus(Long id, StatusProjeto novoStatus) {
        Projeto projeto = buscarPorId(id);
        projeto.setStatus(novoStatus);
        return repository.save(projeto);
    }

    public Projeto atualizar(Long id, ProjetoDTO dto) {
        Projeto projeto = buscarPorId(id);
        Usuario gerente = usuarioService.buscarPorId(dto.getGerenteId());

        if (gerente.getPerfil() != PerfilUsuario.GERENTE && gerente.getPerfil() != PerfilUsuario.ADMINISTRADOR) {
            throw new RegraDeNegocioException("O usuario informado nao tem perfil de GERENTE ou ADMINISTRADOR");
        }

        projeto.setNome(dto.getNome());
        projeto.setDescricao(dto.getDescricao());
        projeto.setDataInicio(dto.getDataInicio());
        projeto.setDataTerminoPrevista(dto.getDataTerminoPrevista());
        projeto.setGerente(gerente);
        return repository.save(projeto);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repository.deleteById(id);
    }

    public ProjetoDTO toDTO(Projeto p) {
        ProjetoDTO dto = new ProjetoDTO();
        dto.setId(p.getId());
        dto.setNome(p.getNome());
        dto.setDescricao(p.getDescricao());
        dto.setDataInicio(p.getDataInicio());
        dto.setDataTerminoPrevista(p.getDataTerminoPrevista());
        dto.setStatus(p.getStatus());
        dto.setGerenteId(p.getGerente().getId());
        dto.setGerenteNome(p.getGerente().getNomeCompleto());
        return dto;
    }
}
