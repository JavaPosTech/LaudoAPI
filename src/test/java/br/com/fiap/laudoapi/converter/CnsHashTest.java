package br.com.fiap.laudoapi.converter;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsHash;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CnsHashTest extends AbstractTest {

    @Autowired
    private CnsHash cnsHash;

    @Test
    void calcularTest() {
        var hash = Assertions.assertDoesNotThrow(() -> cnsHash.calcular("700000000000003"));

        Assertions.assertEquals(64, hash.length());
        Assertions.assertTrue(hash.matches("[0-9a-f]{64}"));
        Assertions.assertEquals(hash, cnsHash.calcular("700000000000003"));
        Assertions.assertNotEquals(hash, cnsHash.calcular("700000000000004"));
        Assertions.assertNotEquals(hash, new CnsHash("tiCqO+nhbm7RwV2IaHN4NF+Gp3NInq7imjmAxrcrNpA=").calcular("700000000000003"));
    }
}