package br.com.fiap.zelo.laudos.usecase.laudo;

import br.com.fiap.zelo.laudos.config.AbstractTest;
import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;
import br.com.fiap.zelo.laudos.core.domain.laudo.Paciente;
import br.com.fiap.zelo.laudos.core.enums.ResultadoExame;
import br.com.fiap.zelo.laudos.core.enums.TipoExame;
import br.com.fiap.zelo.laudos.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.zelo.laudos.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class SalvarLaudoUseCaseTest extends AbstractTest {

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Test
    void executarTest() {
        var laudo = Laudo.receber(
                "LAB-2026-008888",
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                TipoExame.CITOPATOLOGICO,
                ResultadoExame.CITOLOGIA_HSIL,
                LocalDate.now().minusDays(1));

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo));
        Assertions.assertNotNull(laudoRecebido);
    }

    @Test
    void executarComLaudoJaRecebidoTest() {
        var laudo = Laudo.receber(
                "LAB-2026-000001",
                "0000002",
                new Paciente("700000000000001", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now().minusDays(3));

        Assertions.assertThrows(LaudoJaRecebidoException.class, () -> salvarLaudoUseCase.executar(laudo));
    }
}