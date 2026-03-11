package com.exemplo.gestaoprojetos.mapper;

import com.exemplo.gestaoprojetos.model.dto.ProjetoRequestDTO;
import com.exemplo.gestaoprojetos.model.dto.ProjetoResponseDTO;
import com.exemplo.gestaoprojetos.model.entity.Projeto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProjetoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true) // Set by default to EM_ANALISE
    @Mapping(target = "dataRealTermino", ignore = true)
    @Mapping(target = "membros", ignore = true)
    Projeto toEntity(ProjetoRequestDTO dto);

    @Mapping(target = "gerenteResponsavel", ignore = true) // Handled by service
    @Mapping(target = "classificacaoRisco", ignore = true) // Handled by service
    @Mapping(target = "membros", ignore = true) // Handled by service
    ProjetoResponseDTO toResponse(Projeto projeto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataRealTermino", ignore = true)
    @Mapping(target = "membros", ignore = true)
    void updateEntityFromDto(ProjetoRequestDTO dto, @MappingTarget Projeto entity);
}
