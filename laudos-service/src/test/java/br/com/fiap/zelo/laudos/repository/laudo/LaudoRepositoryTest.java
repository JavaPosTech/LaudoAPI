package br.com.fiap.zelo.laudos.repository.laudo;

import br.com.fiap.zelo.laudos.config.AbstractTest;
import br.com.fiap.zelo.laudos.infra.adapter.database.repository.laudo.LaudoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LaudoRepositoryTest extends AbstractTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Test
    void existsByLaboratorioCnesAndProtocoloTest() {
        var existe = Assertions.assertDoesNotThrow(() -> laudoRepository.existsByLaboratorioCnesAndProtocolo("0000002", "LAB-2026-000001"));
        Assertions.assertTrue(existe);
    }
}