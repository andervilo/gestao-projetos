package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.model.enums.ClassificacaoRisco;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class RiscoService {

    public ClassificacaoRisco calcularRisco(BigDecimal orcamento, LocalDate inicio, LocalDate previsaoTermino) {
        long prazoMeses = ChronoUnit.MONTHS.between(inicio, previsaoTermino);

        boolean isOrcamentoBaixo = orcamento.compareTo(new BigDecimal("100000")) <= 0;
        boolean isPrazoBaixo = prazoMeses <= 3;

        if (isOrcamentoBaixo && isPrazoBaixo) {
            return ClassificacaoRisco.BAIXO;
        }

        boolean isOrcamentoAlto = orcamento.compareTo(new BigDecimal("500000")) > 0;
        boolean isPrazoAlto = prazoMeses > 6;

        if (isOrcamentoAlto || isPrazoAlto) {
            return ClassificacaoRisco.ALTO;
        }

        return ClassificacaoRisco.MEDIO;
    }
}
