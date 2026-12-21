package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.exceptions.LaudoNaoEncontradoException;
import br.com.fiap.laudoapi.core.usecase.laudo.buscar.BuscarLaudoUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class BuscarLaudoUseCaseTest extends AbstractTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private BuscarLaudoUseCase buscarLaudoUseCase;

    @Test
    void executarTest() {
        var idLaudo = buscar(laudoRepository, laudo -> laudo.getProtocolo().equals("LAB-2026-000001")).getId();

        var laudo = Assertions.assertDoesNotThrow(() -> buscarLaudoUseCase.executar(idLaudo, ANA_ENFERMEIRA));
        Assertions.assertEquals("***0001", laudo.paciente().cnsMascarado());
    }

    @Test
    void executarComLaudoInexistenteTest() {
        var idLaudo = UUID.randomUUID();

        Assertions.assertThrows(LaudoNaoEncontradoException.class, () -> buscarLaudoUseCase.executar(idLaudo, ANA_ENFERMEIRA));
    }
}