package com.exemplo.gestaoprojetos.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "projeto_membros", uniqueConstraints = @UniqueConstraint(columnNames = { "projeto_id", "membro_id" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetoMembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_id", nullable = false)
    private Projeto projeto;

    @Column(name = "membro_id", nullable = false)
    private Long membroId;
}
