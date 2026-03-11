package com.exemplo.gestaoprojetos.controller;

import com.exemplo.gestaoprojetos.model.dto.MembroAssociacaoDTO;
import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import com.exemplo.gestaoprojetos.service.ProjetoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projetos/{projetoId}/membros")
@RequiredArgsConstructor
public class MembroProjetoController {

    private final ProjetoService projetoService;

    @PostMapping
    public ResponseEntity<Void> associarMembro(@PathVariable Long projetoId,
            @RequestBody @Valid MembroAssociacaoDTO request) {
        projetoService.associarMembro(projetoId, request.getMembroId());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<MembroDTO>> listarMembros(@PathVariable Long projetoId) {
        List<MembroDTO> membros = projetoService.listarMembros(projetoId);
        return ResponseEntity.ok(membros);
    }

    @DeleteMapping("/{membroId}")
    public ResponseEntity<Void> removerMembro(@PathVariable Long projetoId, @PathVariable Long membroId) {
        projetoService.removerMembro(projetoId, membroId);
        return ResponseEntity.noContent().build();
    }
}
