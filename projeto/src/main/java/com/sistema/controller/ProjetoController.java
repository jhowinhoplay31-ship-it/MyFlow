package com.sistema.controller;

import com.sistema.dto.ProjetoDTO;
import com.sistema.enums.StatusProjeto;
import com.sistema.model.Projeto;
import com.sistema.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projetos")
@Tag(name = "Projetos", description = "Gerenciamento de projetos")
public class ProjetoController {

    // Aqui ficam as rotas relacionadas a projetos.
    // O controller recebe a requisicao e chama o service para fazer a regra de negocio.
    @Autowired
    private ProjetoService service;

    @GetMapping
    @Operation(summary = "Listar todos os projetos")
    public ResponseEntity<List<ProjetoDTO>> listar() {
        List<ProjetoDTO> projetosEmDTO = new ArrayList<>();

        for (Projeto projeto : service.listarTodos()) {
            projetosEmDTO.add(service.toDTO(projeto));
        }

        return ResponseEntity.ok(projetosEmDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar projeto por ID")
    public ResponseEntity<ProjetoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.toDTO(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo projeto")
    public ResponseEntity<ProjetoDTO> cadastrar(@Valid @RequestBody ProjetoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.toDTO(service.cadastrar(dto)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar projeto")
    public ResponseEntity<ProjetoDTO> atualizar(@PathVariable Long id, @Valid @RequestBody ProjetoDTO dto) {
        return ResponseEntity.ok(service.toDTO(service.atualizar(id, dto)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar status do projeto")
    public ResponseEntity<ProjetoDTO> alterarStatus(@PathVariable Long id, @RequestParam StatusProjeto status) {
        return ResponseEntity.ok(service.toDTO(service.alterarStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover projeto")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
