package com.exemplo.gestaoprojetos.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjetoRequestDTO {

    @NotBlank(message = "O nome do projeto é obrigatório")
    private String nome;

    @NotNull(message = "A data de início é obrigatória")
    private LocalDate dataInicio;

    @NotNull(message = "A previsão de término é obrigatória")
    private LocalDate previsaoTermino;

    @NotNull(message = "O orçamento total é obrigatório")
    @Positive(message = "O orçamento total deve ser um valor positivo")
    private BigDecimal orcamentoTotal;

    private String descricao;

    @NotNull(message = "O gerente responsável é obrigatório")
    private Long gerenteResponsavelId;
}
