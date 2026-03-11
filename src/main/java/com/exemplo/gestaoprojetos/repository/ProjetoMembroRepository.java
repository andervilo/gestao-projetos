package com.exemplo.gestaoprojetos.repository;

import com.exemplo.gestaoprojetos.model.entity.ProjetoMembro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjetoMembroRepository extends JpaRepository<ProjetoMembro, Long> {

    boolean existsByProjetoIdAndMembroId(Long projetoId, Long membroId);

    @Query("SELECT COUNT(pm) FROM ProjetoMembro pm JOIN pm.projeto p WHERE pm.membroId = :membroId AND p.status NOT IN ('ENCERRADO', 'CANCELADO')")
    long countProjetosAtivosDoMembro(@Param("membroId") Long membroId);

    @Query("SELECT COUNT(DISTINCT pm.membroId) FROM ProjetoMembro pm")
    long countMembrosUnicosAlocados();
}
