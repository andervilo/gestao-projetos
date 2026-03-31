package com.exemplo.gestaoprojetos.exception;

public class PessoaNaoEncontradaException extends RuntimeException {

    public PessoaNaoEncontradaException() {
        super("Pessoa não encontrada.");
    }

    public PessoaNaoEncontradaException(String message) {
        super(message);
    }
}
