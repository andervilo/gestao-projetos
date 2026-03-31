package com.exemplo.gestaoprojetos.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "pessoas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(length = 14, unique = true)
    private String cpf;

    @Column(nullable = false)
    @Builder.Default
    private Boolean funcionario = false;

    @Column(length = 100)
    private String atribuicao;
}
