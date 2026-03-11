package com.exemplo.gestaoprojetos.model.dto;

import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RelatorioPortfolioDTO {

    private Map<StatusProjeto, Long> projetosPorStatus;
    private Map<StatusProjeto, BigDecimal> totalOrcadoPorStatus;
    private Double mediaDuracaoEncerradosDias;
    private Long totalMembrosUnicosAlocados;
}
