package com.exemplo.gestaoprojetos.exception;

public class ExclusaoNaoPermitidaException extends RuntimeException {
    public ExclusaoNaoPermitidaException(String message) {
        super(message);
    }
}
