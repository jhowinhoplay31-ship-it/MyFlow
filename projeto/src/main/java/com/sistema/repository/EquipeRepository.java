package com.sistema.repository;

import com.sistema.model.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {
    // Mesmo vazio, este repository ja permite salvar, listar, buscar e excluir equipes.
}
