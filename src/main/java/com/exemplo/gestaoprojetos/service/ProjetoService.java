package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.exception.ExclusaoNaoPermitidaException;
import com.exemplo.gestaoprojetos.exception.ProjetoNaoEncontradoException;
import com.exemplo.gestaoprojetos.exception.TransicaoStatusInvalidaException;
import com.exemplo.gestaoprojetos.exception.LimiteAlocacaoExcedidoException;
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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjetoService {

    private final ProjetoRepository projetoRepository;
    private final ProjetoMembroRepository projetoMembroRepository;
    private final MembroService membroService;
    private final RiscoService riscoService;
    private final ProjetoMapper projetoMapper;

    @Transactional
    public ProjetoResponseDTO criar(ProjetoRequestDTO request) {
        MembroDTO gerente = membroService.validarGerente(request.getGerenteResponsavelId());

        Projeto projeto = projetoMapper.toEntity(request);
        // Ensure default status is set
        projeto.setStatus(StatusProjeto.EM_ANALISE);
        projeto = projetoRepository.save(projeto);

        return processarRetorno(projeto, gerente);
    }

    @Transactional(readOnly = true)
    public Page<ProjetoResponseDTO> listar(Specification<Projeto> spec, Pageable pageable) {
        return projetoRepository.findAll(spec, pageable)
                .map(this::processarRetorno);
    }

    @Transactional(readOnly = true)
    public ProjetoResponseDTO buscarPorId(Long id) {
        return projetoRepository.findById(id)
                .map(this::processarRetorno)
                .orElseThrow(ProjetoNaoEncontradoException::new);
    }

    @Transactional
    public ProjetoResponseDTO atualizar(Long id, ProjetoRequestDTO request) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        MembroDTO gerente = membroService.validarGerente(request.getGerenteResponsavelId());

        projetoMapper.updateEntityFromDto(request, projeto);
        projeto = projetoRepository.save(projeto);

        return processarRetorno(projeto, gerente);
    }

    @Transactional
    public void excluir(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        if (!projeto.getStatus().podeSerExcluido()) {
            throw new ExclusaoNaoPermitidaException(
                    "Projetos com status " + projeto.getStatus() + " não podem ser excluídos.");
        }

        projetoRepository.delete(projeto);
    }

    @Transactional
    public void avancarStatus(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        StatusProjeto proximoStatus = projeto.getStatus().proximo();
        if (proximoStatus == null) {
            throw new TransicaoStatusInvalidaException("O projeto já está num status terminal e não pode avançar.");
        }

        projeto.setStatus(proximoStatus);

        if (proximoStatus == StatusProjeto.ENCERRADO) {
            projeto.setDataRealTermino(LocalDate.now());
        }

        projetoRepository.save(projeto);
    }

    @Transactional
    public void cancelar(Long id) {
        Projeto projeto = projetoRepository.findById(id)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        if (projeto.getStatus() == StatusProjeto.CANCELADO) {
            throw new TransicaoStatusInvalidaException("O projeto já está cancelado.");
        }

        projeto.setStatus(StatusProjeto.CANCELADO);
        projetoRepository.save(projeto);
    }

    @Transactional
    public void associarMembro(Long projetoId, Long membroId) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        membroService.validarMembroFuncionario(membroId);

        if (projeto.getMembros().size() >= 10) {
            throw new LimiteAlocacaoExcedidoException("O projeto já atingiu o limite máximo de 10 membros.");
        }

        if (projetoMembroRepository.existsByProjetoIdAndMembroId(projetoId, membroId)) {
            // Idempotent: already added
            return;
        }

        long projetosAtivosDoMembro = projetoMembroRepository.countProjetosAtivosDoMembro(membroId);
        if (projetosAtivosDoMembro >= 3) {
            throw new LimiteAlocacaoExcedidoException(
                    "O membro já está alocado em " + projetosAtivosDoMembro + " projetos ativos.");
        }

        ProjetoMembro projetoMembro = ProjetoMembro.builder()
                .projeto(projeto)
                .membroId(membroId)
                .build();

        projeto.getMembros().add(projetoMembro);
        projetoRepository.save(projeto);
    }

    @Transactional(readOnly = true)
    public List<MembroDTO> listarMembros(Long projetoId) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        return projeto.getMembros().stream()
                .map(pm -> membroService.buscarMembroSeguro(pm.getMembroId()))
                .toList();
    }

    @Transactional
    public void removerMembro(Long projetoId, Long membroId) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(ProjetoNaoEncontradoException::new);

        projeto.getMembros().removeIf(pm -> pm.getMembroId().equals(membroId));
        projetoRepository.save(projeto);
    }

    // Helper to calculate risk and fetch manager details
    private ProjetoResponseDTO processarRetorno(Projeto projeto) {
        MembroDTO gerente = membroService.buscarMembroSeguro(projeto.getGerenteResponsavelId());
        return processarRetorno(projeto, gerente);
    }

    private ProjetoResponseDTO processarRetorno(Projeto projeto, MembroDTO gerente) {
        ClassificacaoRisco risco = riscoService.calcularRisco(
                projeto.getOrcamentoTotal(),
                projeto.getDataInicio(),
                projeto.getPrevisaoTermino());

        ProjetoResponseDTO dto = projetoMapper.toResponse(projeto);
        dto.setClassificacaoRisco(risco);
        dto.setGerenteResponsavel(gerente);

        List<MembroDTO> membrosDetalhes = projeto.getMembros().stream()
                .map(pm -> membroService.buscarMembroSeguro(pm.getMembroId()))
                .toList();
        dto.setMembros(membrosDetalhes);

        return dto;
    }
}
