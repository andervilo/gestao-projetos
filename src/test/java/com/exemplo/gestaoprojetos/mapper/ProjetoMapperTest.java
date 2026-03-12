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
        // given
        ProjetoRequestDTO dto = new ProjetoRequestDTO();
        dto.setNome("Projeto X");
        dto.setGerenteResponsavelId(10L);
        dto.setOrcamentoTotal(new BigDecimal("50000"));
        dto.setDataInicio(LocalDate.now());
        dto.setPrevisaoTermino(LocalDate.now().plusMonths(3));

        // when
        Projeto entity = mapper.toEntity(dto);

        // then
        assertThat(entity).isNotNull();
        assertThat(entity.getNome()).isEqualTo("Projeto X");
        assertThat(entity.getGerenteResponsavelId()).isEqualTo(10L);
        assertThat(entity.getOrcamentoTotal()).isEqualTo(new BigDecimal("50000"));
        assertThat(entity.getDataInicio()).isEqualTo(dto.getDataInicio());
        assertThat(entity.getPrevisaoTermino()).isEqualTo(dto.getPrevisaoTermino());

        // Ignored fields
        assertThat(entity.getId()).isNull();
        assertThat(entity.getStatus()).isEqualTo(com.exemplo.gestaoprojetos.model.enums.StatusProjeto.EM_ANALISE);
        assertThat(entity.getDataRealTermino()).isNull();
        assertThat(entity.getMembros()).isEmpty();
    }

    @Test
    @DisplayName("deve converter Entity para ProjetoResponseDTO")
    void deveConverterEntityParaResponse() {
        // given
        Projeto entity = new Projeto();
        entity.setId(100L);
        entity.setNome("Projeto Y");
        entity.setOrcamentoTotal(new BigDecimal("10000"));
        entity.setDataInicio(LocalDate.now());

        // when
        ProjetoResponseDTO dto = mapper.toResponse(entity);

        // then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(100L);
        assertThat(dto.getNome()).isEqualTo("Projeto Y");
        assertThat(dto.getOrcamentoTotal()).isEqualTo(new BigDecimal("10000"));
        assertThat(dto.getDataInicio()).isEqualTo(entity.getDataInicio());

        // Ignored fields (treated by service later)
        assertThat(dto.getGerenteResponsavel()).isNull();
        assertThat(dto.getClassificacaoRisco()).isNull();
        assertThat(dto.getMembros()).isNull();
    }

    @Test
    @DisplayName("deve atualizar Entidade a partir do DTO")
    void deveAtualizarEntidadeMapeandoDTO() {
        // given
        ProjetoRequestDTO dto = new ProjetoRequestDTO();
        dto.setNome("Novo Nome");
        dto.setOrcamentoTotal(new BigDecimal("60000"));

        Projeto entity = new Projeto();
        entity.setId(99L);
        entity.setNome("Nome Antigo");
        entity.setOrcamentoTotal(new BigDecimal("5000"));

        // when
        mapper.updateEntityFromDto(dto, entity);

        // then
        assertThat(entity.getNome()).isEqualTo("Novo Nome");
        assertThat(entity.getOrcamentoTotal()).isEqualTo(new BigDecimal("60000"));

        // Ensure id is not mixed
        assertThat(entity.getId()).isEqualTo(99L);
    }
}
