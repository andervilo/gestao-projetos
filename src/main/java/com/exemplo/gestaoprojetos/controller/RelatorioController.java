package com.exemplo.gestaoprojetos.controller;

import com.exemplo.gestaoprojetos.model.dto.RelatorioPortfolioDTO;
import com.exemplo.gestaoprojetos.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
public class RelatorioController {

    private final RelatorioService relatorioService;

    @GetMapping("/portfolio")
    public ResponseEntity<RelatorioPortfolioDTO> gerarRelatorioPortfolio() {
        RelatorioPortfolioDTO relatorio = relatorioService.gerarRelatorioPortfolio();
        return ResponseEntity.ok(relatorio);
    }
}
