package br.com.fiap.laudoapi.domain.regra;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.UUID;

@SpringBootTest
class RegraClassificacaoTest extends AbstractTest {

    @Test
    void vigenteEmTest() {
        var regra = new RegraClassificacao(
                UUID.randomUUID(),
                1,
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                Classificacao.CRITICO,
                "Suspeita de câncer: solicitar biópsia.",
                7,
                LocalDate.now().minusYears(1),
                LocalDate.now().plusYears(1));

        Assertions.assertTrue(regra.vigenteEm(LocalDate.now()));
        Assertions.assertFalse(regra.vigenteEm(LocalDate.now().minusYears(2)));
        Assertions.assertFalse(regra.vigenteEm(LocalDate.now().plusYears(2)));
    }
}