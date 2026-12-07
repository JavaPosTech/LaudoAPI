package br.com.fiap.zelo.laudos.domain.laudo;

import br.com.fiap.zelo.laudos.config.AbstractTest;
import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;
import br.com.fiap.zelo.laudos.core.domain.laudo.Paciente;
import br.com.fiap.zelo.laudos.core.enums.ResultadoExame;
import br.com.fiap.zelo.laudos.core.enums.SituacaoLaudo;
import br.com.fiap.zelo.laudos.core.enums.TipoExame;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class LaudoTest extends AbstractTest {

    @Test
    void receberTest() {
        var laudo = Assertions.assertDoesNotThrow(() -> Laudo.receber(
                " LAB-2026-000123 ",
                "0000002",
                new Paciente("700000000000003", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now()));

        Assertions.assertNotNull(laudo.getId());
        Assertions.assertEquals("LAB-2026-000123", laudo.getProtocolo());
        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudo.getSituacao());
        Assertions.assertNull(laudo.getClassificacao());
    }

    @Test
    void receberComResultadoIncompativelTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        var excecao = Assertions.assertThrows(IllegalArgumentException.class, () -> Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                paciente,
                TipoExame.DNA_HPV,
                ResultadoExame.BI_RADS_5,
                LocalDate.now()));

        Assertions.assertEquals("O resultado BI_RADS_5 não é válido para o exame DNA_HPV!", excecao.getMessage());
    }

    @Test
    void receberComDataFuturaTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        var excecao = Assertions.assertThrows(IllegalArgumentException.class, () -> Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                paciente,
                TipoExame.CITOPATOLOGICO,
                ResultadoExame.CITOLOGIA_LSIL,
                LocalDate.now().plusDays(1)));

        Assertions.assertEquals("A data do resultado não pode estar no futuro!", excecao.getMessage());
    }
}