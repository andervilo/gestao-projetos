package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.client.MembroApiClient;
import com.exemplo.gestaoprojetos.exception.GerenteNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.MembroNaoElegivelException;
import com.exemplo.gestaoprojetos.exception.MembroNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.ServicoExternoIndisponivelException;
import com.exemplo.gestaoprojetos.model.dto.MembroDTO;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MembroService {

    private final MembroApiClient membroApiClient;

    public MembroDTO validarGerente(Long gerenteId) {
        try {
            MembroDTO membro = membroApiClient.buscarMembroPorId(gerenteId);
            if (!"gerente".equalsIgnoreCase(membro.getAtribuicao())) {
                throw new MembroNaoElegivelException(
                        "O membro informado não tem a atribuição de gerente para assumir projetos.");
            }
            return membro;
        } catch (FeignException.NotFound e) {
            throw new GerenteNaoEncontradoException();
        } catch (FeignException e) {
            throw new ServicoExternoIndisponivelException("Serviço de membros indisponível: " + e.getMessage());
        }
    }

    public MembroDTO validarMembroFuncionario(Long membroId) {
        try {
            MembroDTO membro = membroApiClient.buscarMembroPorId(membroId);
            if (!"funcionario".equalsIgnoreCase(membro.getAtribuicao())
                    && !"funcionário".equalsIgnoreCase(membro.getAtribuicao())) {
                throw new MembroNaoElegivelException("O membro não tem a atribuição de funcionário.");
            }
            return membro;
        } catch (FeignException.NotFound e) {
            throw new MembroNaoEncontradoException();
        } catch (FeignException e) {
            throw new ServicoExternoIndisponivelException("Serviço de membros indisponível: " + e.getMessage());
        }
    }

    public MembroDTO buscarMembroSeguro(Long id) {
        try {
            return membroApiClient.buscarMembroPorId(id);
        } catch (FeignException e) {
            // Em caso de falha (ex: listar projetos), retornamos um DTO fallback para não
            // quebrar a listagem toda
            return MembroDTO.builder()
                    .id(id)
                    .nome("Membro Desconhecido (API Indisponível)")
                    .atribuicao("desconhecido")
                    .build();
        }
    }
}
