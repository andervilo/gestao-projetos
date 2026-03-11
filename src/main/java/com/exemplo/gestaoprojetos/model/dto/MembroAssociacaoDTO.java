package com.exemplo.gestaoprojetos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembroAssociacaoDTO {

    @NotNull(message = "O ID do membro é obrigatório")
    private Long membroId;
}
