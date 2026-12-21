package br.com.fiap.laudoapi.domain.outbox;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.outbox.PoliticaNovaTentativa;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
class PoliticaNovaTentativaTest extends AbstractTest {

    @Test
    void proximaTentativaTest() {
        var agora = LocalDateTime.of(2026, 12, 1, 10, 0);

        Assertions.assertEquals(agora.plusSeconds(2), PoliticaNovaTentativa.proximaTentativa(1, agora));
        Assertions.assertEquals(agora.plusSeconds(4), PoliticaNovaTentativa.proximaTentativa(2, agora));
        Assertions.assertEquals(agora.plusSeconds(256), PoliticaNovaTentativa.proximaTentativa(8, agora));
        Assertions.assertEquals(agora.plusSeconds(300), PoliticaNovaTentativa.proximaTentativa(9, agora));
        Assertions.assertEquals(agora.plusSeconds(300), PoliticaNovaTentativa.proximaTentativa(40, agora));
    }

    @Test
    void esgotouTest() {
        Assertions.assertFalse(PoliticaNovaTentativa.esgotou(9));
        Assertions.assertTrue(PoliticaNovaTentativa.esgotou(10));
    }

    @Test
    void resumirErroTest() {
        Assertions.assertEquals(500, PoliticaNovaTentativa.resumirErro("x".repeat(600)).length());
        Assertions.assertEquals("Broker fora do ar!", PoliticaNovaTentativa.resumirErro("Broker fora do ar!"));
        Assertions.assertEquals("Falha sem mensagem!", PoliticaNovaTentativa.resumirErro(null));
    }
}