package com.exemplo.gestaoprojetos.service;

import com.exemplo.gestaoprojetos.model.enums.ClassificacaoRisco;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class RiscoServiceTest {

    @InjectMocks
    private RiscoService riscoService;

    @Nested
    @DisplayName("calcularRisco")
    class CalcularRisco {

        @ParameterizedTest(name = "Orçamento: {0}, Diferença de meses: {1} -> Esperado: {2}")
        @CsvSource({
                "100000, 3, BAIXO", // Limite do orçamento baixo e prazo baixo
                "99999, 2, BAIXO", // Abaixo dos limites
                "500001, 3, ALTO", // Orçamento alto (prazo irrelevante para ALTO)
                "500001, 7, ALTO", // Orçamento alto e prazo alto
                "100000, 7, ALTO", // Orçamento baixo, mas prazo alto
                "200000, 4, MEDIO", // Valores intermediários
                "500000, 6, MEDIO", // Limites superiores para MEDIO
                "100001, 3, MEDIO", // Estourou orçamento de BAIXO, prazo OK
                "100000, 4, MEDIO" // Orçamento OK para BAIXO, mas estourou prazo
        })
        @DisplayName("deve calcular corretamente a classificação do risco")
        void deveCalcularRiscoCorretamente(String orcamento, int mesesParaFrente, String resultadoEsperado) {
            // given
            BigDecimal valorOrcamento = new BigDecimal(orcamento);
            LocalDate inicio = LocalDate.now();
            LocalDate termino = inicio.plusMonths(mesesParaFrente);

            ClassificacaoRisco riscoEsperado = ClassificacaoRisco.valueOf(resultadoEsperado);

            // when
            ClassificacaoRisco riscoCalculado = riscoService.calcularRisco(valorOrcamento, inicio, termino);

            // then
            assertThat(riscoCalculado).isEqualTo(riscoEsperado);
        }
    }
}
