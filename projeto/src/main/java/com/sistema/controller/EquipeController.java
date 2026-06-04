package com.sistema.controller;

import com.sistema.dto.EquipeDTO;
import com.sistema.model.Equipe;
import com.sistema.service.EquipeService;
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
@RequestMapping("/api/v1/equipes")
@Tag(name = "Equipes", description = "Gerenciamento de equipes")
public class EquipeController {

    // Rotas da parte de equipes.
    // Exemplo: listar equipes, cadastrar equipe e adicionar membro.
    @Autowired
    private EquipeService service;

    @GetMapping
    @Operation(summary = "Listar todas as equipes")
    public ResponseEntity<List<EquipeDTO>> listar() {
        List<EquipeDTO> equipesEmDTO = new ArrayList<>();

        for (Equipe equipe : service.listarTodas()) {
            equipesEmDTO.add(service.toDTO(equipe));
        }

        return ResponseEntity.ok(equipesEmDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar equipe por ID")
    public ResponseEntity<EquipeDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.toDTO(service.buscarPorId(id)));
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova equipe")
    public ResponseEntity<EquipeDTO> cadastrar(@Valid @RequestBody EquipeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.toDTO(service.cadastrar(dto)));
    }

    @PostMapping("/{equipeId}/membros/{usuarioId}")
    @Operation(summary = "Adicionar membro a equipe")
    public ResponseEntity<EquipeDTO> adicionarMembro(@PathVariable Long equipeId, @PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.toDTO(service.adicionarMembro(equipeId, usuarioId)));
    }

    @DeleteMapping("/{equipeId}/membros/{usuarioId}")
    @Operation(summary = "Remover membro da equipe")
    public ResponseEntity<EquipeDTO> removerMembro(@PathVariable Long equipeId, @PathVariable Long usuarioId) {
        return ResponseEntity.ok(service.toDTO(service.removerMembro(equipeId, usuarioId)));
    }

    @PostMapping("/{equipeId}/projetos/{projetoId}")
    @Operation(summary = "Vincular equipe a projeto")
    public ResponseEntity<EquipeDTO> vincularProjeto(@PathVariable Long equipeId, @PathVariable Long projetoId) {
        return ResponseEntity.ok(service.toDTO(service.vincularProjeto(equipeId, projetoId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover equipe")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
