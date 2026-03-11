package com.exemplo.gestaoprojetos.repository;

import com.exemplo.gestaoprojetos.model.entity.Projeto;
import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class ProjetoSpecification {

    public static Specification<Projeto> comNome(String nome) {
        return (root, query, builder) -> {
            if (nome == null || nome.trim().isEmpty())
                return builder.conjunction();
            return builder.like(builder.lower(root.get("nome")), "%" + nome.toLowerCase() + "%");
        };
    }

    public static Specification<Projeto> comStatus(StatusProjeto status) {
        return (root, query, builder) -> {
            if (status == null)
                return builder.conjunction();
            return builder.equal(root.get("status"), status);
        };
    }

    public static Specification<Projeto> comDataInicioDe(LocalDate dataInicioDe) {
        return (root, query, builder) -> {
            if (dataInicioDe == null)
                return builder.conjunction();
            return builder.greaterThanOrEqualTo(root.get("dataInicio"), dataInicioDe);
        };
    }

    public static Specification<Projeto> comDataInicioAte(LocalDate dataInicioAte) {
        return (root, query, builder) -> {
            if (dataInicioAte == null)
                return builder.conjunction();
            return builder.lessThanOrEqualTo(root.get("dataInicio"), dataInicioAte);
        };
    }
}
