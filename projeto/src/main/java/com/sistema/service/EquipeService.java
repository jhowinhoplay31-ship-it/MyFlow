package com.sistema.service;

import com.sistema.dto.EquipeDTO;
import com.sistema.exception.RecursoNaoEncontradoException;
import com.sistema.exception.RegraDeNegocioException;
import com.sistema.model.Equipe;
import com.sistema.model.Projeto;
import com.sistema.model.Usuario;
import com.sistema.repository.EquipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EquipeService {

    // Esta classe cuida das regras de equipes.
    // Ela tambem busca usuarios e projetos quando precisa ligar uma coisa na outra.
    @Autowired
    private EquipeRepository repository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProjetoService projetoService;

    public List<Equipe> listarTodas() {
        return repository.findAll();
    }

    public Equipe buscarPorId(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Equipe nao encontrada com id: " + id));
    }

    public Equipe cadastrar(EquipeDTO dto) {
        Equipe equipe = new Equipe(dto.getNome(), dto.getDescricao());

        if (dto.getMembroIds() != null) {
            List<Usuario> membros = new ArrayList<>();
            for (Long membroId : dto.getMembroIds()) {
                membros.add(usuarioService.buscarPorId(membroId));
            }
            equipe.setMembros(membros);
        }

        if (dto.getProjetoIds() != null) {
            List<Projeto> projetos = new ArrayList<>();
            for (Long projetoId : dto.getProjetoIds()) {
                projetos.add(projetoService.buscarPorId(projetoId));
            }
            equipe.setProjetos(projetos);
        }

        return repository.save(equipe);
    }

    public Equipe adicionarMembro(Long equipeId, Long usuarioId) {
        Equipe equipe = buscarPorId(equipeId);
        Usuario usuario = usuarioService.buscarPorId(usuarioId);

        boolean jaEMembro = false;

        for (Usuario membro : equipe.getMembros()) {
            if (membro.getId().equals(usuarioId)) {
                jaEMembro = true;
            }
        }

        if (jaEMembro) {
            throw new RegraDeNegocioException("Usuario ja e membro desta equipe");
        }

        equipe.getMembros().add(usuario);
        return repository.save(equipe);
    }

    public Equipe removerMembro(Long equipeId, Long usuarioId) {
        Equipe equipe = buscarPorId(equipeId);
        equipe.getMembros().removeIf(m -> m.getId().equals(usuarioId));
        return repository.save(equipe);
    }

    public Equipe vincularProjeto(Long equipeId, Long projetoId) {
        Equipe equipe = buscarPorId(equipeId);
        Projeto projeto = projetoService.buscarPorId(projetoId);

        boolean jaVinculado = false;

        for (Projeto projetoDaEquipe : equipe.getProjetos()) {
            if (projetoDaEquipe.getId().equals(projetoId)) {
                jaVinculado = true;
            }
        }

        if (jaVinculado) {
            throw new RegraDeNegocioException("Projeto ja esta vinculado a esta equipe");
        }

        equipe.getProjetos().add(projeto);
        return repository.save(equipe);
    }

    public void remover(Long id) {
        buscarPorId(id);
        repository.deleteById(id);
    }

    public EquipeDTO toDTO(Equipe e) {
        EquipeDTO dto = new EquipeDTO();
        dto.setId(e.getId());
        dto.setNome(e.getNome());
        dto.setDescricao(e.getDescricao());

        List<String> nomesDosMembros = new ArrayList<>();
        for (Usuario membro : e.getMembros()) {
            nomesDosMembros.add(membro.getNomeCompleto());
        }

        List<String> nomesDosProjetos = new ArrayList<>();
        for (Projeto projeto : e.getProjetos()) {
            nomesDosProjetos.add(projeto.getNome());
        }

        dto.setMembroNomes(nomesDosMembros);
        dto.setProjetoNomes(nomesDosProjetos);
        return dto;
    }
}
