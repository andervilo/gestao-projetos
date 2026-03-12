package com.exemplo.gestaoprojetos.controller;

import com.exemplo.gestaoprojetos.config.SecurityConfig;
import com.exemplo.gestaoprojetos.model.dto.RelatorioPortfolioDTO;
import com.exemplo.gestaoprojetos.service.RelatorioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RelatorioController.class)
@Import(SecurityConfig.class)
class RelatorioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RelatorioService relatorioService;

    @Test
    @WithMockUser
    @DisplayName("deve gerar relatorio de portfolio com sucesso")
    void deveGerarRelatorioPortfolio() throws Exception {
        // given
        RelatorioPortfolioDTO relatorio = new RelatorioPortfolioDTO();
        relatorio.setTotalMembrosUnicosAlocados(10L);
        relatorio.setMediaDuracaoEncerradosDias(45.5);

        when(relatorioService.gerarRelatorioPortfolio()).thenReturn(relatorio);

        // when & then
        mockMvc.perform(get("/api/relatorios/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMembrosUnicosAlocados").value(10L))
                .andExpect(jsonPath("$.mediaDuracaoEncerradosDias").value(45.5));
    }

    @Test
    @DisplayName("deve retornar 401 Unauthorized se nao estiver logado")
    void deveBarrerAcessoSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/relatorios/portfolio"))
                .andExpect(status().isUnauthorized());
    }
}
