package br.com.fiap.laudoapi.domain.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PacienteTest extends AbstractTest {

    @Test
    void cnsMascaradoTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        Assertions.assertEquals("***0003", paciente.cnsMascarado());
    }

    @Test
    void toStringTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        Assertions.assertFalse(paciente.toString().contains("700000000000003"));
        Assertions.assertTrue(paciente.toString().contains("***0003"));
    }
}