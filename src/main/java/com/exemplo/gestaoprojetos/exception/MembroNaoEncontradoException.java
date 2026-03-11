package com.exemplo.gestaoprojetos.exception;

public class MembroNaoEncontradoException extends RuntimeException {
    public MembroNaoEncontradoException() {
        super("Membro não encontrado na API externa");
    }
}
