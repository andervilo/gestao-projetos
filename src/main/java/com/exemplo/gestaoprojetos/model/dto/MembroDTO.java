package com.exemplo.gestaoprojetos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembroDTO {

    private Long id;
    private String nome;
    private String atribuicao;
}
