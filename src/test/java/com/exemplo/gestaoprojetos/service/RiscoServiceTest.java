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
                "100000, 3, BAIXO", 
                "99999, 2, BAIXO", 
                "500001, 3, ALTO", 
                "500001, 7, ALTO", 
                "100000, 7, ALTO", 
                "200000, 4, MEDIO", 
                "500000, 6, MEDIO", 
                "100001, 3, MEDIO", 
                "100000, 4, MEDIO" 
        })
        @DisplayName("deve calcular corretamente a classificação do risco")
        void deveCalcularRiscoCorretamente(String orcamento, int mesesParaFrente, String resultadoEsperado) {
            
            BigDecimal valorOrcamento = new BigDecimal(orcamento);
            LocalDate inicio = LocalDate.now();
            LocalDate termino = inicio.plusMonths(mesesParaFrente);

            ClassificacaoRisco riscoEsperado = ClassificacaoRisco.valueOf(resultadoEsperado);

            
            ClassificacaoRisco riscoCalculado = riscoService.calcularRisco(valorOrcamento, inicio, termino);

            
            assertThat(riscoCalculado).isEqualTo(riscoEsperado);
        }
    }
}
