package com.sistema.repository;

import com.sistema.enums.StatusProjeto;
import com.sistema.model.Projeto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {
    // Metodos de busca prontos para usar no service, se forem necessarios.
    List<Projeto> findByStatus(StatusProjeto status);
    List<Projeto> findByGerenteId(Long gerenteId);
}
