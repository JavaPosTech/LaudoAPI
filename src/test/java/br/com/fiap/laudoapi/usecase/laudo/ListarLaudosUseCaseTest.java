package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.usecase.laudo.listar.ListarLaudosUseCase;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class ListarLaudosUseCaseTest extends AbstractTest {

    @Autowired
    private ListarLaudosUseCase listarLaudosUseCase;

    @Test
    void executarTest() {
        var filtro = new FiltroLaudos("0000001", null, null, null, null, null, null);

        var pagina = Assertions.assertDoesNotThrow(() -> listarLaudosUseCase.executar(filtro, 0, 1, ANA_ENFERMEIRA));

        Assertions.assertEquals(1, pagina.conteudo().size());
        Assertions.assertEquals(2, pagina.totalElementos());
        Assertions.assertEquals(2, pagina.totalPaginas());
        Assertions.assertEquals("LAB-2026-000001", pagina.conteudo().getFirst().protocolo());
    }

    @Test
    void executarComPaginacaoInvalidaTest() {
        var filtro = new FiltroLaudos(null, null, null, null, null, null, null);

        Assertions.assertThrows(IllegalArgumentException.class, () -> listarLaudosUseCase.executar(filtro, -1, 20, ANA_ENFERMEIRA));
        Assertions.assertThrows(IllegalArgumentException.class, () -> listarLaudosUseCase.executar(filtro, 0, 0, ANA_ENFERMEIRA));
        Assertions.assertThrows(IllegalArgumentException.class, () -> listarLaudosUseCase.executar(filtro, 0, 101, ANA_ENFERMEIRA));
    }

    @Test
    void executarComPeriodoInvertidoTest() {
        var filtro = new FiltroLaudos(null, null, null, null, null, LocalDate.now(), LocalDate.now().minusDays(1));

        Assertions.assertThrows(IllegalArgumentException.class, () -> listarLaudosUseCase.executar(filtro, 0, 20, ANA_ENFERMEIRA));
    }
}