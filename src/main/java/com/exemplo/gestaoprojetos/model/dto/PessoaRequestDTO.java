package com.exemplo.gestaoprojetos.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PessoaRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 200, message = "O nome deve ter no máximo 200 caracteres")
    private String nome;

    private LocalDate dataNascimento;

    @Size(max = 14, message = "O CPF deve ter no máximo 14 caracteres")
    private String cpf;

    private Boolean funcionario;

    @Size(max = 100, message = "A atribuição deve ter no máximo 100 caracteres")
    private String atribuicao;
}
