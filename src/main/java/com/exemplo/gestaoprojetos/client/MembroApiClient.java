package com.exemplo.gestaoprojetos.client;

import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "membro-api", url = "${membro-api.url}")
public interface MembroApiClient {

    @GetMapping("/api/membros")
    List<MembroDTO> listarMembros();

    @GetMapping("/api/membros/{id}")
    MembroDTO buscarMembroPorId(@PathVariable("id") Long id);
}
