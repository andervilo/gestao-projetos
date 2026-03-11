package com.exemplo.gestaoprojetos.exception;

public class ProjetoNaoEncontradoException extends RuntimeException {
    public ProjetoNaoEncontradoException() {
        super("Projeto não encontrado");
    }
}
