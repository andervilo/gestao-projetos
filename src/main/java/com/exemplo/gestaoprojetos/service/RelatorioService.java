package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.model.dto.RelatorioPortfolioDTO;
import com.exemplo.gestaoprojetos.model.entity.Projeto;
import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import com.exemplo.gestaoprojetos.repository.ProjetoMembroRepository;
import com.exemplo.gestaoprojetos.repository.ProjetoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RelatorioService {

    private final ProjetoRepository projetoRepository;
    private final ProjetoMembroRepository projetoMembroRepository;

    @Transactional(readOnly = true)
    public RelatorioPortfolioDTO gerarRelatorioPortfolio() {
        List<Projeto> projetos = projetoRepository.findAll();

        Map<StatusProjeto, Long> contagemPorStatus = projetos.stream()
                .collect(Collectors.groupingBy(Projeto::getStatus, Collectors.counting()));

        // Preencher status faltantes com zero
        for (StatusProjeto status : StatusProjeto.values()) {
            contagemPorStatus.putIfAbsent(status, 0L);
        }

        Map<StatusProjeto, BigDecimal> orcamentoPorStatus = projetos.stream()
                .collect(Collectors.groupingBy(
                        Projeto::getStatus,
                        Collectors.mapping(
                                Projeto::getOrcamentoTotal,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))));

        for (StatusProjeto status : StatusProjeto.values()) {
            orcamentoPorStatus.putIfAbsent(status, BigDecimal.ZERO);
        }

        double mediaDuracao = projetos.stream()
                .filter(p -> p.getStatus() == StatusProjeto.ENCERRADO && p.getDataRealTermino() != null)
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getDataInicio(), p.getDataRealTermino()))
                .average()
                .orElse(0.0);

        long membrosUnicos = projetoMembroRepository.countMembrosUnicosAlocados();

        return RelatorioPortfolioDTO.builder()
                .projetosPorStatus(contagemPorStatus)
                .totalOrcadoPorStatus(orcamentoPorStatus)
                .mediaDuracaoEncerradosDias(mediaDuracao)
                .totalMembrosUnicosAlocados(membrosUnicos)
                .build();
    }
}
