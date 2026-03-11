package com.exemplo.gestaoprojetos.exception;

public class GerenteNaoEncontradoException extends RuntimeException {
    public GerenteNaoEncontradoException() {
        super("Gerente responsável não encontrado na API externa");
    }
}
