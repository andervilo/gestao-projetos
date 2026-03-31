package com.exemplo.gestaoprojetos.exception;

public class CpfDuplicadoException extends RuntimeException {

    public CpfDuplicadoException() {
        super("Já existe uma pessoa cadastrada com este CPF.");
    }
}
