package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.model.dto.RelatorioPortfolioDTO;
import com.exemplo.gestaoprojetos.model.entity.Projeto;
import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import com.exemplo.gestaoprojetos.repository.ProjetoMembroRepository;
import com.exemplo.gestaoprojetos.repository.ProjetoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RelatorioServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private ProjetoMembroRepository projetoMembroRepository;

    @InjectMocks
    private RelatorioService relatorioService;

    @Nested
    @DisplayName("gerarRelatorioPortfolio")
    class GerarRelatorioPortfolio {

        @Test
        @DisplayName("deve gerar relatorio corretamente quando banco possui projetos variados")
        void deveGerarRelatorioPortfolioComProjetosVarios() {
            // given
            Projeto p1 = criarProjetoCom(StatusProjeto.EM_ANALISE, "1000", null, null);
            Projeto p2 = criarProjetoCom(StatusProjeto.EM_ANALISE, "2000", null, null);
            Projeto p3 = criarProjetoCom(StatusProjeto.CANCELADO, "3000", null, null);
            Projeto p4 = criarProjetoCom(StatusProjeto.ENCERRADO, "5000", LocalDate.of(2023, 1, 1),
                    LocalDate.of(2023, 1, 11)); // 10 dias
            Projeto p5 = criarProjetoCom(StatusProjeto.ENCERRADO, "5000", LocalDate.of(2023, 1, 1),
                    LocalDate.of(2023, 1, 21)); // 20 dias

            when(projetoRepository.findAll()).thenReturn(Arrays.asList(p1, p2, p3, p4, p5));
            when(projetoMembroRepository.countMembrosUnicosAlocados()).thenReturn(15L);

            // when
            RelatorioPortfolioDTO relatorio = relatorioService.gerarRelatorioPortfolio();

            // then
            assertThat(relatorio.getProjetosPorStatus()).contains(
                    entry(StatusProjeto.EM_ANALISE, 2L),
                    entry(StatusProjeto.CANCELADO, 1L),
                    entry(StatusProjeto.ENCERRADO, 2L),
                    entry(StatusProjeto.INICIADO, 0L),
                    entry(StatusProjeto.PLANEJADO, 0L));

            assertThat(relatorio.getTotalOrcadoPorStatus()).contains(
                    entry(StatusProjeto.EM_ANALISE, new BigDecimal("3000")),
                    entry(StatusProjeto.CANCELADO, new BigDecimal("3000")),
                    entry(StatusProjeto.ENCERRADO, new BigDecimal("10000")),
                    entry(StatusProjeto.INICIADO, BigDecimal.ZERO),
                    entry(StatusProjeto.PLANEJADO, BigDecimal.ZERO));

            // Média de 10 e 20 = 15.0 dias
            assertThat(relatorio.getMediaDuracaoEncerradosDias()).isEqualTo(15.0);
            assertThat(relatorio.getTotalMembrosUnicosAlocados()).isEqualTo(15L);
        }

        @Test
        @DisplayName("deve gerar relatorio zerado quando banco nao possui projetos")
        void deveGerarRelatorioZeradoQuandoVazio() {
            // given
            when(projetoRepository.findAll()).thenReturn(Collections.emptyList());
            when(projetoMembroRepository.countMembrosUnicosAlocados()).thenReturn(0L);

            // when
            RelatorioPortfolioDTO relatorio = relatorioService.gerarRelatorioPortfolio();

            // then
            assertThat(relatorio.getProjetosPorStatus()).contains(
                    entry(StatusProjeto.EM_ANALISE, 0L),
                    entry(StatusProjeto.INICIADO, 0L),
                    entry(StatusProjeto.PLANEJADO, 0L),
                    entry(StatusProjeto.EM_ANDAMENTO, 0L),
                    entry(StatusProjeto.ENCERRADO, 0L),
                    entry(StatusProjeto.CANCELADO, 0L));

            assertThat(relatorio.getTotalOrcadoPorStatus()).contains(
                    entry(StatusProjeto.EM_ANALISE, BigDecimal.ZERO),
                    entry(StatusProjeto.INICIADO, BigDecimal.ZERO),
                    entry(StatusProjeto.PLANEJADO, BigDecimal.ZERO),
                    entry(StatusProjeto.EM_ANDAMENTO, BigDecimal.ZERO),
                    entry(StatusProjeto.ENCERRADO, BigDecimal.ZERO),
                    entry(StatusProjeto.CANCELADO, BigDecimal.ZERO));

            assertThat(relatorio.getMediaDuracaoEncerradosDias()).isEqualTo(0.0);
            assertThat(relatorio.getTotalMembrosUnicosAlocados()).isEqualTo(0L);
        }

        private Projeto criarProjetoCom(StatusProjeto status, String orcamento, LocalDate dataInicio,
                LocalDate dataTermino) {
            Projeto p = new Projeto();
            p.setStatus(status);
            p.setOrcamentoTotal(new BigDecimal(orcamento));
            p.setDataInicio(dataInicio);
            p.setDataRealTermino(dataTermino);
            return p;
        }
    }
}
