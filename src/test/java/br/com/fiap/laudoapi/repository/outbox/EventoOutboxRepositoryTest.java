package br.com.fiap.laudoapi.repository.outbox;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Limit;

import java.time.LocalDateTime;

@SpringBootTest
class EventoOutboxRepositoryTest extends AbstractTest {

    @Autowired
    private EventoOutboxRepository eventoOutboxRepository;

    @Test
    void buscarProntosParaPublicarTest() {
        Assertions.assertDoesNotThrow(() -> eventoOutboxRepository.buscarProntosParaPublicar(SituacaoEvento.PENDENTE, LocalDateTime.now(), Limit.of(50)));
    }

    @Test
    void countBySituacaoTest() {
        Assertions.assertDoesNotThrow(() -> eventoOutboxRepository.countBySituacao(SituacaoEvento.PENDENTE));
    }

    @Test
    void reprocessarTest() {
        Assertions.assertDoesNotThrow(() -> eventoOutboxRepository.reprocessar(SituacaoEvento.FALHA, SituacaoEvento.PENDENTE));
    }
}