package br.com.fiap.laudoapi.usecase.outbox;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.outbox.reprocessar.ReprocessarEventosFalhaUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class ReprocessarEventosFalhaUseCaseTest extends AbstractTest {

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private EventoOutboxRepository eventoOutboxRepository;

    @Autowired
    private ReprocessarEventosFalhaUseCase reprocessarEventosFalhaUseCase;

    @Test
    void executarTest() {
        var laudo = Laudo.receber(
                "LAB-2026-004001",
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now());

        var laudoId = salvarLaudoUseCase.executar(laudo, LAB_CENTRAL).laudoId();
        var evento = buscar(eventoOutboxRepository, outbox -> outbox.getLaudoId().equals(laudoId));

        evento.setTentativas(10);
        evento.setSituacao(SituacaoEvento.FALHA);
        evento.setUltimoErro("O Kafka não confirmou a mensagem do tópico achados.classificados em 10 segundos!");

        var reprocessamento = Assertions.assertDoesNotThrow(() -> reprocessarEventosFalhaUseCase.executar(LUCIA_GESTORA));
        Assertions.assertEquals(1, reprocessamento.reprocessados());

        var eventoReprocessado = eventoOutboxRepository.findById(evento.getId()).orElseThrow();

        Assertions.assertEquals(SituacaoEvento.PENDENTE, eventoReprocessado.getSituacao());
        Assertions.assertEquals(0, eventoReprocessado.getTentativas());
        Assertions.assertNull(eventoReprocessado.getProximaTentativa());
        Assertions.assertEquals("O Kafka não confirmou a mensagem do tópico achados.classificados em 10 segundos!", eventoReprocessado.getUltimoErro());
    }

    @Test
    void executarSemEventosEmFalhaTest() {
        var reprocessamento = Assertions.assertDoesNotThrow(() -> reprocessarEventosFalhaUseCase.executar(LUCIA_GESTORA));
        Assertions.assertEquals(0, reprocessamento.reprocessados());
    }
}