package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.client.MembroApiClient;
import com.exemplo.gestaoprojetos.exception.GerenteNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.MembroNaoElegivelException;
import com.exemplo.gestaoprojetos.exception.MembroNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.ServicoExternoIndisponivelException;
import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.Charset;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MembroServiceTest {

    @Mock
    private MembroApiClient membroApiClient;

    @InjectMocks
    private MembroService membroService;

    private MembroDTO criarMembro(Long id, String nome, String atribuicao) {
        return MembroDTO.builder()
                .id(id)
                .nome(nome)
                .atribuicao(atribuicao)
                .build();
    }

    private Request criarRequest() {
        return Request.create(Request.HttpMethod.GET, "url", Collections.emptyMap(), null, Charset.defaultCharset(),
                null);
    }

    @Nested
    @DisplayName("validarGerente")
    class ValidarGerente {

        @Test
        @DisplayName("deve retornar membro quando eh um gerente valido")
        void deveRetornarMembroQuandoGerenteValido() {
            // given
            Long gerenteId = 1L;
            MembroDTO membro = criarMembro(gerenteId, "João", "gerente");
            when(membroApiClient.buscarMembroPorId(gerenteId)).thenReturn(membro);

            // when
            MembroDTO resultado = membroService.validarGerente(gerenteId);

            // then
            assertThat(resultado).isNotNull();
            assertThat(resultado.getId()).isEqualTo(gerenteId);
            assertThat(resultado.getAtribuicao()).isEqualTo("gerente");
        }

        @Test
        @DisplayName("deve lancar excecao quando membro nao tem atribuicao de gerente")
        void deveLancarExcecaoQuandoNaoEhGerente() {
            // given
            Long gerenteId = 1L;
            MembroDTO membro = criarMembro(gerenteId, "Maria", "funcionario");
            when(membroApiClient.buscarMembroPorId(gerenteId)).thenReturn(membro);

            // when & then
            assertThatThrownBy(() -> membroService.validarGerente(gerenteId))
                    .isInstanceOf(MembroNaoElegivelException.class)
                    .hasMessageContaining("atribuição de gerente");
        }

        @Test
        @DisplayName("deve lancar excecao especifica quando api retorna 404")
        void deveLancarExcecaoQuandoRetorna404() {
            // given
            Long gerenteId = 99L;
            FeignException.NotFound notFound = new FeignException.NotFound(
                    "Not found", criarRequest(), null, null);
            when(membroApiClient.buscarMembroPorId(gerenteId)).thenThrow(notFound);

            // when & then
            assertThatThrownBy(() -> membroService.validarGerente(gerenteId))
                    .isInstanceOf(GerenteNaoEncontradoException.class);
        }

        @Test
        @DisplayName("deve lancar excecao de servico indisponivel para outros erros de api")
        void deveLancarExcecaoServicoIndisponivel() {
            // given
            Long gerenteId = 1L;
            FeignException badRequest = new FeignException.BadRequest(
                    "Bad request", criarRequest(), null, null);
            when(membroApiClient.buscarMembroPorId(gerenteId)).thenThrow(badRequest);

            // when & then
            assertThatThrownBy(() -> membroService.validarGerente(gerenteId))
                    .isInstanceOf(ServicoExternoIndisponivelException.class)
                    .hasMessageContaining("Serviço de membros indisponível");
        }
    }

    @Nested
    @DisplayName("validarMembroFuncionario")
    class ValidarMembroFuncionario {

        @Test
        @DisplayName("deve retornar membro quando eh um funcionario valido")
        void deveRetornarMembroQuandoFuncionarioValido() {
            // given
            Long membroId = 2L;
            MembroDTO membro = criarMembro(membroId, "Pedro", "funcionario");
            when(membroApiClient.buscarMembroPorId(membroId)).thenReturn(membro);

            // when
            MembroDTO resultado = membroService.validarMembroFuncionario(membroId);

            // then
            assertThat(resultado).isNotNull();
            assertThat(resultado.getAtribuicao()).isEqualTo("funcionario");
        }

        @Test
        @DisplayName("deve aceitar funcionario com acento")
        void deveAceitarFuncionarioComAcento() {
            // given
            Long membroId = 2L;
            MembroDTO membro = criarMembro(membroId, "Ana", "funcionário");
            when(membroApiClient.buscarMembroPorId(membroId)).thenReturn(membro);

            // when
            MembroDTO resultado = membroService.validarMembroFuncionario(membroId);

            // then
            assertThat(resultado).isNotNull();
            assertThat(resultado.getAtribuicao()).isEqualTo("funcionário");
        }

        @Test
        @DisplayName("deve lancar excecao quando membro nao tem atribuicao de funcionario")
        void deveLancarExcecaoQuandoNaoEhFuncionario() {
            // given
            Long membroId = 2L;
            MembroDTO membro = criarMembro(membroId, "Lucas", "gerente");
            when(membroApiClient.buscarMembroPorId(membroId)).thenReturn(membro);

            // when & then
            assertThatThrownBy(() -> membroService.validarMembroFuncionario(membroId))
                    .isInstanceOf(MembroNaoElegivelException.class)
                    .hasMessageContaining("atribuição de funcionário");
        }

        @Test
        @DisplayName("deve lancar excecao especifica quando api retorna 404")
        void deveLancarExcecaoQuandoRetorna404() {
            // given
            Long membroId = 99L;
            FeignException.NotFound notFound = new FeignException.NotFound(
                    "Not found", criarRequest(), null, null);
            when(membroApiClient.buscarMembroPorId(membroId)).thenThrow(notFound);

            // when & then
            assertThatThrownBy(() -> membroService.validarMembroFuncionario(membroId))
                    .isInstanceOf(MembroNaoEncontradoException.class);
        }

        @Test
        @DisplayName("deve lancar excecao de servico indisponivel para outros erros de api")
        void deveLancarExcecaoServicoIndisponivel() {
            // given
            Long membroId = 2L;
            FeignException internalError = new FeignException.InternalServerError(
                    "Error", criarRequest(), null, null);
            when(membroApiClient.buscarMembroPorId(membroId)).thenThrow(internalError);

            // when & then
            assertThatThrownBy(() -> membroService.validarMembroFuncionario(membroId))
                    .isInstanceOf(ServicoExternoIndisponivelException.class)
                    .hasMessageContaining("Serviço de membros indisponível");
        }
    }

    @Nested
    @DisplayName("buscarMembroSeguro")
    class BuscarMembroSeguro {

        @Test
        @DisplayName("deve retornar membro real se api responder")
        void deveRetornarMembroReal() {
            // given
            Long id = 3L;
            MembroDTO membro = criarMembro(id, "Carlos", "gerente");
            when(membroApiClient.buscarMembroPorId(id)).thenReturn(membro);

            // when
            MembroDTO resultado = membroService.buscarMembroSeguro(id);

            // then
            assertThat(resultado.getNome()).isEqualTo("Carlos");
        }

        @Test
        @DisplayName("deve retornar membro com nome fallback e mesmo id quando api falhar com FeignException")
        void deveRetornarFallbackSeServicoFalhar() {
            // given
            Long id = 3L;
            FeignException falha = new FeignException.InternalServerError("Error", criarRequest(), null, null);
            when(membroApiClient.buscarMembroPorId(id)).thenThrow(falha);

            // when
            MembroDTO resultado = membroService.buscarMembroSeguro(id);

            // then
            assertThat(resultado.getId()).isEqualTo(id);
            assertThat(resultado.getNome()).isEqualTo("Membro Desconhecido (API Indisponível)");
            assertThat(resultado.getAtribuicao()).isEqualTo("desconhecido");
        }
    }
}
