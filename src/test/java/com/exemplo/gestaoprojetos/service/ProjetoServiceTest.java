package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.exception.ExclusaoNaoPermitidaException;
import com.exemplo.gestaoprojetos.exception.LimiteAlocacaoExcedidoException;
import com.exemplo.gestaoprojetos.exception.ProjetoNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.TransicaoStatusInvalidaException;
import com.exemplo.gestaoprojetos.mapper.ProjetoMapper;
import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import com.exemplo.gestaoprojetos.model.dto.ProjetoRequestDTO;
import com.exemplo.gestaoprojetos.model.dto.ProjetoResponseDTO;
import com.exemplo.gestaoprojetos.model.entity.Projeto;
import com.exemplo.gestaoprojetos.model.entity.ProjetoMembro;
import com.exemplo.gestaoprojetos.model.enums.ClassificacaoRisco;
import com.exemplo.gestaoprojetos.model.enums.StatusProjeto;
import com.exemplo.gestaoprojetos.repository.ProjetoMembroRepository;
import com.exemplo.gestaoprojetos.repository.ProjetoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository projetoRepository;

    @Mock
    private ProjetoMembroRepository projetoMembroRepository;

    @Mock
    private MembroService membroService;

    @Mock
    private RiscoService riscoService;

    @Mock
    private ProjetoMapper projetoMapper;

    @InjectMocks
    private ProjetoService projetoService;

    private MembroDTO gerenteFake;
    private MembroDTO funcionarioFake;
    private Projeto projetoFake;
    private ProjetoRequestDTO requestFake;

    @BeforeEach
    void setup() {
        gerenteFake = MembroDTO.builder().id(1L).nome("Gerente").atribuicao("gerente").build();
        funcionarioFake = MembroDTO.builder().id(2L).nome("Funcionario").atribuicao("funcionario").build();

        projetoFake = new Projeto();
        projetoFake.setId(10L);
        projetoFake.setNome("Projeto Teste");
        projetoFake.setStatus(StatusProjeto.EM_ANALISE);
        projetoFake.setOrcamentoTotal(new BigDecimal("10000"));
        projetoFake.setDataInicio(LocalDate.now());
        projetoFake.setPrevisaoTermino(LocalDate.now().plusMonths(2));
        projetoFake.setGerenteResponsavelId(1L);
        projetoFake.setMembros(new ArrayList<>());

        requestFake = new ProjetoRequestDTO();
        requestFake.setNome("Projeto Teste");
        requestFake.setGerenteResponsavelId(1L);
    }

    private void mockProcessarRetornoBasico() {
        when(riscoService.calcularRisco(any(), any(), any())).thenReturn(ClassificacaoRisco.BAIXO);
        ProjetoResponseDTO resp = new ProjetoResponseDTO();
        resp.setId(10L);
        when(projetoMapper.toResponse(any(Projeto.class))).thenReturn(resp);
    }

    @Nested
    @DisplayName("criar")
    class Criar {
        @Test
        @DisplayName("deve criar um projeto com status default EM_ANALISE")
        void deveCriarProjetoCorretamente() {
            // given
            when(membroService.validarGerente(requestFake.getGerenteResponsavelId())).thenReturn(gerenteFake);
            when(projetoMapper.toEntity(requestFake)).thenReturn(projetoFake);
            when(projetoRepository.save(any(Projeto.class))).thenReturn(projetoFake);
            mockProcessarRetornoBasico();

            // when
            ProjetoResponseDTO resp = projetoService.criar(requestFake);

            // then
            assertThat(resp).isNotNull();
            verify(projetoRepository).save(any(Projeto.class));
            assertThat(projetoFake.getStatus()).isEqualTo(StatusProjeto.EM_ANALISE);
        }
    }

    @Nested
    @DisplayName("buscarPorId")
    class BuscarPorId {
        @Test
        @DisplayName("deve retornar o projeto mapeado quando id for encontrado")
        void deveRetornarProjeto() {
            // given
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.buscarMembroSeguro(1L)).thenReturn(gerenteFake);
            mockProcessarRetornoBasico();

            // when
            ProjetoResponseDTO resp = projetoService.buscarPorId(10L);

            // then
            assertThat(resp).isNotNull();
        }

        @Test
        @DisplayName("deve lancar excecao quando projeto nao encontrado")
        void deveLancarExcecaoNaoEncontrado() {
            // given
            when(projetoRepository.findById(99L)).thenReturn(Optional.empty());

            // when & then
            assertThatThrownBy(() -> projetoService.buscarPorId(99L))
                    .isInstanceOf(ProjetoNaoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("atualizar")
    class Atualizar {
        @Test
        @DisplayName("deve atualizar projeto com sucesso")
        void deveAtualizarProjeto() {
            // given
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.validarGerente(requestFake.getGerenteResponsavelId())).thenReturn(gerenteFake);
            doNothing().when(projetoMapper).updateEntityFromDto(requestFake, projetoFake);
            when(projetoRepository.save(projetoFake)).thenReturn(projetoFake);
            mockProcessarRetornoBasico();

            // when
            ProjetoResponseDTO resp = projetoService.atualizar(10L, requestFake);

            // then
            assertThat(resp).isNotNull();
            verify(projetoRepository).save(projetoFake);
        }
    }

    @Nested
    @DisplayName("excluir")
    class Excluir {
        @Test
        @DisplayName("deve permitir exclusao de projetos com status EM_ANALISE")
        void deveExcluirEmAnalise() {
            // given
            projetoFake.setStatus(StatusProjeto.EM_ANALISE);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when
            projetoService.excluir(10L);

            // then
            verify(projetoRepository).delete(projetoFake);
        }

        @Test
        @DisplayName("nao deve permitir exclusao de projetos INICIADOS")
        void naoDeveExcluirIniciados() {
            // given
            projetoFake.setStatus(StatusProjeto.INICIADO);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when & then
            assertThatThrownBy(() -> projetoService.excluir(10L))
                    .isInstanceOf(ExclusaoNaoPermitidaException.class)
                    .hasMessageContaining("não podem ser excluídos");

            verify(projetoRepository, never()).delete((Projeto) any());
        }
    }

    @Nested
    @DisplayName("avancarStatus")
    class AvancarStatus {
        @Test
        @DisplayName("deve avancar de EM_ANALISE para ANALISE_REALIZADA")
        void deveAvancarStatusSimples() {
            // given
            projetoFake.setStatus(StatusProjeto.EM_ANALISE);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when
            projetoService.avancarStatus(10L);

            // then
            assertThat(projetoFake.getStatus()).isEqualTo(StatusProjeto.ANALISE_REALIZADA);
            verify(projetoRepository).save(projetoFake);
        }

        @Test
        @DisplayName("deve definir data de termino real se avancar para ENCERRADO")
        void deveDefinirDataSeEncerrado() {
            // given
            projetoFake.setStatus(StatusProjeto.EM_ANDAMENTO);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when
            projetoService.avancarStatus(10L);

            // then
            assertThat(projetoFake.getStatus()).isEqualTo(StatusProjeto.ENCERRADO);
            assertThat(projetoFake.getDataRealTermino()).isNotNull();
            verify(projetoRepository).save(projetoFake);
        }

        @Test
        @DisplayName("nao deve avancar status de projetos cancelados")
        void naoDeveAvancarCancelados() {
            // given
            projetoFake.setStatus(StatusProjeto.CANCELADO);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when & then
            assertThatThrownBy(() -> projetoService.avancarStatus(10L))
                    .isInstanceOf(TransicaoStatusInvalidaException.class)
                    .hasMessageContaining("status terminal");
        }
    }

    @Nested
    @DisplayName("cancelar")
    class Cancelar {
        @Test
        @DisplayName("deve cancelar projeto")
        void deveCancelarProjeto() {
            // given
            projetoFake.setStatus(StatusProjeto.EM_ANALISE);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when
            projetoService.cancelar(10L);

            // then
            assertThat(projetoFake.getStatus()).isEqualTo(StatusProjeto.CANCELADO);
            verify(projetoRepository).save(projetoFake);
        }

        @Test
        @DisplayName("nao deve cancelar projeto ja cancelado")
        void naoDeveCancelarProjetoJaCancelado() {
            // given
            projetoFake.setStatus(StatusProjeto.CANCELADO);
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));

            // when & then
            assertThatThrownBy(() -> projetoService.cancelar(10L))
                    .isInstanceOf(TransicaoStatusInvalidaException.class)
                    .hasMessageContaining("já está cancelado");
        }
    }

    @Nested
    @DisplayName("associarMembro")
    class AssociarMembro {
        @Test
        @DisplayName("deve associar membro quando regras sao cumpridas")
        void deveAssociarMembroValido() {
            // given
            Long membroId = 2L;
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.validarMembroFuncionario(membroId)).thenReturn(funcionarioFake);
            when(projetoMembroRepository.existsByProjetoIdAndMembroId(10L, membroId)).thenReturn(false);
            when(projetoMembroRepository.countProjetosAtivosDoMembro(membroId)).thenReturn(1L);

            // when
            projetoService.associarMembro(10L, membroId);

            // then
            assertThat(projetoFake.getMembros()).hasSize(1);
            assertThat(projetoFake.getMembros().get(0).getMembroId()).isEqualTo(membroId);
            verify(projetoRepository).save(projetoFake);
        }

        @Test
        @DisplayName("nao deve adicionar se o membro ja estiver associado (idempotente)")
        void naoDeveAdicionarDuplicado() {
            // given
            Long membroId = 2L;
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.validarMembroFuncionario(membroId)).thenReturn(funcionarioFake);
            when(projetoMembroRepository.existsByProjetoIdAndMembroId(10L, membroId)).thenReturn(true);

            // when
            projetoService.associarMembro(10L, membroId);

            // then
            assertThat(projetoFake.getMembros()).isEmpty(); // Nao foi adicionado na memoria
            verify(projetoRepository, never()).save(projetoFake);
        }

        @Test
        @DisplayName("deve lancar excecao quando projeto ja tem 10 membros")
        void limiteMembrosNoProjeto() {
            // given
            for (int i = 0; i < 10; i++) {
                projetoFake.getMembros().add(new ProjetoMembro());
            }
            Long membroId = 2L;
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.validarMembroFuncionario(membroId)).thenReturn(funcionarioFake);

            // when & then
            assertThatThrownBy(() -> projetoService.associarMembro(10L, membroId))
                    .isInstanceOf(LimiteAlocacaoExcedidoException.class)
                    .hasMessageContaining("limite máximo de 10 membros");
        }

        @Test
        @DisplayName("deve lancar excecao quando membro ja esta em 3 projetos ativos")
        void limiteMembrosPorProjetosAtivos() {
            // given
            Long membroId = 2L;
            when(projetoRepository.findById(10L)).thenReturn(Optional.of(projetoFake));
            when(membroService.validarMembroFuncionario(membroId)).thenReturn(funcionarioFake);
            when(projetoMembroRepository.existsByProjetoIdAndMembroId(10L, membroId)).thenReturn(false);
            when(projetoMembroRepository.countProjetosAtivosDoMembro(membroId)).thenReturn(3L);

            // when & then
            assertThatThrownBy(() -> projetoService.associarMembro(10L, membroId))
                    .isInstanceOf(LimiteAlocacaoExcedidoException.class)
                    .hasMessageContaining("já está alocado em 3 projetos");
        }
    }
}
