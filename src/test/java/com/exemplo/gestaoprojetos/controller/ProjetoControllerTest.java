package com.exemplo.gestaoprojetos.controller;

import com.exemplo.gestaoprojetos.config.SecurityConfig;
import com.exemplo.gestaoprojetos.model.dto.ProjetoRequestDTO;
import com.exemplo.gestaoprojetos.model.dto.ProjetoResponseDTO;
import com.exemplo.gestaoprojetos.service.ProjetoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjetoController.class)
@Import(SecurityConfig.class)
class ProjetoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjetoService projetoService;

    @Test
    @WithMockUser
    @DisplayName("deve criar um projeto com sucesso")
    void deveCriarProjeto() throws Exception {
        // given
        ProjetoRequestDTO request = new ProjetoRequestDTO();
        request.setNome("Projeto X");
        request.setGerenteResponsavelId(1L);
        request.setDataInicio(LocalDate.now());
        request.setPrevisaoTermino(LocalDate.now().plusDays(10));
        request.setOrcamentoTotal(new BigDecimal("10000.0"));

        ProjetoResponseDTO response = new ProjetoResponseDTO();
        response.setId(100L);
        response.setNome("Projeto X");

        when(projetoService.criar(any(ProjetoRequestDTO.class))).thenReturn(response);

        // when & then
        mockMvc.perform(post("/api/projetos")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100L))
                .andExpect(jsonPath("$.nome").value("Projeto X"));
    }

    @Test
    @WithMockUser
    @DisplayName("deve listar projetos paginados")
    @SuppressWarnings("unchecked")
    void deveListarProjetos() throws Exception {
        // given
        ProjetoResponseDTO p1 = new ProjetoResponseDTO();
        p1.setId(1L);
        p1.setNome("Proj 1");

        Page<ProjetoResponseDTO> page = new PageImpl<>(List.of(p1), PageRequest.of(0, 10), 1);

        when(projetoService.listar(any(Specification.class), any())).thenReturn(page);

        // when & then
        mockMvc.perform(get("/api/projetos?page=0&size=10&nome=Proj"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].nome").value("Proj 1"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser
    @DisplayName("deve buscar projeto por id")
    void deveBuscarPorId() throws Exception {
        // given
        ProjetoResponseDTO response = new ProjetoResponseDTO();
        response.setId(2L);
        response.setNome("Find Me");

        when(projetoService.buscarPorId(2L)).thenReturn(response);

        // when & then
        mockMvc.perform(get("/api/projetos/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.nome").value("Find Me"));
    }

    @Test
    @WithMockUser
    @DisplayName("deve atualizar projeto com sucesso")
    void deveAtualizarProjeto() throws Exception {
        // given
        ProjetoRequestDTO request = new ProjetoRequestDTO();
        request.setNome("Novo Nome");
        request.setGerenteResponsavelId(1L);
        request.setDataInicio(LocalDate.now());
        request.setPrevisaoTermino(LocalDate.now().plusDays(10));
        request.setOrcamentoTotal(new BigDecimal("10000.0"));

        ProjetoResponseDTO response = new ProjetoResponseDTO();
        response.setId(2L);
        response.setNome("Novo Nome");

        when(projetoService.atualizar(eq(2L), any(ProjetoRequestDTO.class))).thenReturn(response);

        // when & then
        mockMvc.perform(put("/api/projetos/2")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo Nome"));
    }

    @Test
    @WithMockUser
    @DisplayName("deve excluir projeto com sucesso")
    void deveExcluirProjeto() throws Exception {
        // given
        doNothing().when(projetoService).excluir(2L);

        // when & then
        mockMvc.perform(delete("/api/projetos/2")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    @DisplayName("deve avancar status do projeto com sucesso")
    void deveAvancarStatus() throws Exception {
        // given
        doNothing().when(projetoService).avancarStatus(2L);

        // when & then
        mockMvc.perform(patch("/api/projetos/2/avancar")
                .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @DisplayName("deve cancelar projeto com sucesso")
    void deveCancelarProjeto() throws Exception {
        // given
        doNothing().when(projetoService).cancelar(2L);

        // when & then
        mockMvc.perform(patch("/api/projetos/2/cancelar")
                .with(csrf()))
                .andExpect(status().isOk());
    }
}
