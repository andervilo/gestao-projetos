package com.exemplo.gestaoprojetos.mapper;

import com.exemplo.gestaoprojetos.model.dto.ProjetoRequestDTO;
import com.exemplo.gestaoprojetos.model.dto.ProjetoResponseDTO;
import com.exemplo.gestaoprojetos.model.entity.Projeto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ProjetoMapperTest {

    private final ProjetoMapper mapper = Mappers.getMapper(ProjetoMapper.class);

    @Test
    @DisplayName("deve converter ProjetoRequestDTO para Entity")
    void deveConverterRequestParaEntity() {
        
        ProjetoRequestDTO dto = new ProjetoRequestDTO();
        dto.setNome("Projeto X");
        dto.setGerenteResponsavelId(10L);
        dto.setOrcamentoTotal(new BigDecimal("50000"));
        dto.setDataInicio(LocalDate.now());
        dto.setPrevisaoTermino(LocalDate.now().plusMonths(3));

        
        Projeto entity = mapper.toEntity(dto);

        
        assertThat(entity).isNotNull();
        assertThat(entity.getNome()).isEqualTo("Projeto X");
        assertThat(entity.getGerenteResponsavelId()).isEqualTo(10L);
        assertThat(entity.getOrcamentoTotal()).isEqualTo(new BigDecimal("50000"));
        assertThat(entity.getDataInicio()).isEqualTo(dto.getDataInicio());
        assertThat(entity.getPrevisaoTermino()).isEqualTo(dto.getPrevisaoTermino());

        
        assertThat(entity.getId()).isNull();
        assertThat(entity.getStatus()).isEqualTo(com.exemplo.gestaoprojetos.model.enums.StatusProjeto.EM_ANALISE);
        assertThat(entity.getDataRealTermino()).isNull();
        assertThat(entity.getMembros()).isEmpty();
    }

    @Test
    @DisplayName("deve converter Entity para ProjetoResponseDTO")
    void deveConverterEntityParaResponse() {
        
        Projeto entity = new Projeto();
        entity.setId(100L);
        entity.setNome("Projeto Y");
        entity.setOrcamentoTotal(new BigDecimal("10000"));
        entity.setDataInicio(LocalDate.now());

        
        ProjetoResponseDTO dto = mapper.toResponse(entity);

        
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(100L);
        assertThat(dto.getNome()).isEqualTo("Projeto Y");
        assertThat(dto.getOrcamentoTotal()).isEqualTo(new BigDecimal("10000"));
        assertThat(dto.getDataInicio()).isEqualTo(entity.getDataInicio());

        
        assertThat(dto.getGerenteResponsavel()).isNull();
        assertThat(dto.getClassificacaoRisco()).isNull();
        assertThat(dto.getMembros()).isNull();
    }

    @Test
    @DisplayName("deve atualizar Entidade a partir do DTO")
    void deveAtualizarEntidadeMapeandoDTO() {
        
        ProjetoRequestDTO dto = new ProjetoRequestDTO();
        dto.setNome("Novo Nome");
        dto.setOrcamentoTotal(new BigDecimal("60000"));

        Projeto entity = new Projeto();
        entity.setId(99L);
        entity.setNome("Nome Antigo");
        entity.setOrcamentoTotal(new BigDecimal("5000"));

        
        mapper.updateEntityFromDto(dto, entity);

        
        assertThat(entity.getNome()).isEqualTo("Novo Nome");
        assertThat(entity.getOrcamentoTotal()).isEqualTo(new BigDecimal("60000"));

        
        assertThat(entity.getId()).isEqualTo(99L);
    }
}
