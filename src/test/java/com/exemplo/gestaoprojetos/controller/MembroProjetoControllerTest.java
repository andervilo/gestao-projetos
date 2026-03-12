package com.exemplo.gestaoprojetos.controller;

import com.exemplo.gestaoprojetos.config.SecurityConfig;
import com.exemplo.gestaoprojetos.model.dto.MembroAssociacaoDTO;
import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import com.exemplo.gestaoprojetos.service.ProjetoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MembroProjetoController.class)
@Import(SecurityConfig.class)
class MembroProjetoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProjetoService projetoService;

    @Test
    @WithMockUser
    @DisplayName("deve associar um membro ao projeto com sucesso")
    void deveAssociarMembro() throws Exception {
        // given
        MembroAssociacaoDTO request = new MembroAssociacaoDTO();
        request.setMembroId(2L);

        doNothing().when(projetoService).associarMembro(1L, 2L);

        // when & then
        mockMvc.perform(post("/api/projetos/1/membros")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    @DisplayName("nao deve associar se o id do membro nao for enviado (Validation)")
    void naoDeveAssociarSemMembroId() throws Exception {
        // given
        MembroAssociacaoDTO request = new MembroAssociacaoDTO();
        // membroId nulo

        // when & then
        mockMvc.perform(post("/api/projetos/1/membros")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    @WithMockUser
    @DisplayName("deve listar membros do projeto")
    void deveListarMembros() throws Exception {
        // given
        MembroDTO membro = new MembroDTO();
        membro.setId(2L);
        membro.setNome("João");
        membro.setAtribuicao("Desenvolvedor");

        when(projetoService.listarMembros(1L)).thenReturn(List.of(membro));

        // when & then
        mockMvc.perform(get("/api/projetos/1/membros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].id").value(2L))
                .andExpect(jsonPath("$.[0].nome").value("João"))
                .andExpect(jsonPath("$.[0].atribuicao").value("Desenvolvedor"));
    }

    @Test
    @WithMockUser
    @DisplayName("deve remover membro do projeto com sucesso")
    void deveRemoverMembro() throws Exception {
        // given
        doNothing().when(projetoService).removerMembro(1L, 2L);

        // when & then
        mockMvc.perform(delete("/api/projetos/1/membros/2")
                .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
