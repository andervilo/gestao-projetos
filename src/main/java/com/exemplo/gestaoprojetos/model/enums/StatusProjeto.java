package com.exemplo.gestaoprojetos.model.enums;

public enum StatusProjeto {

    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    private static final StatusProjeto[] SEQUENCIA = {
            EM_ANALISE, ANALISE_REALIZADA, ANALISE_APROVADA,
            INICIADO, PLANEJADO, EM_ANDAMENTO, ENCERRADO
    };

    public StatusProjeto proximo() {
        for (int i = 0; i < SEQUENCIA.length - 1; i++) {
            if (SEQUENCIA[i] == this) {
                return SEQUENCIA[i + 1];
            }
        }
        return null; // ENCERRADO ou CANCELADO não tem próximo
    }

    public boolean podeSerExcluido() {
        return this != INICIADO && this != EM_ANDAMENTO && this != ENCERRADO;
    }

    public boolean isTerminal() {
        return this == ENCERRADO || this == CANCELADO;
    }
}
