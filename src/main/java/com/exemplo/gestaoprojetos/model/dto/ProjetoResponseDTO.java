package com.exemplo.gestaoprojetos.model.dto;

import com.exemplo.gestaoprojetos.model.enums.ClassificacaoRisco;
import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoResponseDTO {

    private Long id;
    private String nome;
    private LocalDate dataInicio;
    private LocalDate previsaoTermino;
    private LocalDate dataRealTermino;
    private BigDecimal orcamentoTotal;
    private String descricao;
    private MembroDTO gerenteResponsavel;
    private StatusProjeto status;
    private ClassificacaoRisco classificacaoRisco;
    private List<MembroDTO> membros;
}
