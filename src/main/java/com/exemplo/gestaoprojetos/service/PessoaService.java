package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.exception.CpfDuplicadoException;
import com.exemplo.gestaoprojetos.exception.PessoaNaoEncontradaException;
import com.exemplo.gestaoprojetos.model.dto.PessoaRequestDTO;
import com.exemplo.gestaoprojetos.model.dto.PessoaResponseDTO;
import com.exemplo.gestaoprojetos.model.entity.Pessoa;
import com.exemplo.gestaoprojetos.repository.PessoaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PessoaService {

    private final PessoaRepository pessoaRepository;

    @Transactional
    public PessoaResponseDTO criar(PessoaRequestDTO request) {
        validarCpfUnico(request.getCpf(), null);
        Pessoa pessoa = toEntity(request);
        pessoa = pessoaRepository.save(pessoa);
        return toResponseDTO(pessoa);
    }

    @Transactional(readOnly = true)
    public Page<PessoaResponseDTO> listar(Pageable pageable) {
        return pessoaRepository.findAll(pageable).map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public PessoaResponseDTO buscarPorId(Long id) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(PessoaNaoEncontradaException::new);
        return toResponseDTO(pessoa);
    }

    @Transactional
    public PessoaResponseDTO atualizar(Long id, PessoaRequestDTO request) {
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(PessoaNaoEncontradaException::new);

        validarCpfUnico(request.getCpf(), id);

        pessoa.setNome(request.getNome());
        pessoa.setDataNascimento(request.getDataNascimento());
        pessoa.setCpf(request.getCpf());
        pessoa.setFuncionario(request.getFuncionario() != null ? request.getFuncionario() : false);
        pessoa.setAtribuicao(request.getAtribuicao());

        pessoa = pessoaRepository.save(pessoa);
        return toResponseDTO(pessoa);
    }

    @Transactional
    public void excluir(Long id) {
        if (!pessoaRepository.existsById(id)) {
            throw new PessoaNaoEncontradaException();
        }
        pessoaRepository.deleteById(id);
    }

    private void validarCpfUnico(String cpf, Long idAtual) {
        if (cpf == null || cpf.isBlank()) {
            return;
        }
        pessoaRepository.findByCpf(cpf).ifPresent(existente -> {
            if (!existente.getId().equals(idAtual)) {
                throw new CpfDuplicadoException();
            }
        });
    }

    private Pessoa toEntity(PessoaRequestDTO dto) {
        return Pessoa.builder()
                .nome(dto.getNome())
                .dataNascimento(dto.getDataNascimento())
                .cpf(dto.getCpf())
                .funcionario(dto.getFuncionario() != null ? dto.getFuncionario() : false)
                .atribuicao(dto.getAtribuicao())
                .build();
    }

    private PessoaResponseDTO toResponseDTO(Pessoa pessoa) {
        return PessoaResponseDTO.builder()
                .id(pessoa.getId())
                .nome(pessoa.getNome())
                .dataNascimento(pessoa.getDataNascimento())
                .cpf(pessoa.getCpf())
                .funcionario(pessoa.getFuncionario())
                .atribuicao(pessoa.getAtribuicao())
                .build();
    }
}
