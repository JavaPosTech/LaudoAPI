package br.com.fiap.laudoapi.usecase.outbox;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.exceptions.PublicacaoEventoException;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.core.gateway.outbox.PublicadorEventos;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@SpringBootTest
class PublicarEventosComFalhaTest extends AbstractTest {

    private static final PublicadorEventos PUBLICADOR_FORA_DO_AR = (topico, chave, tipo, payload) -> {
        throw new PublicacaoEventoException("O Kafka não confirmou a mensagem do tópico " + topico + " em 10 segundos!", null);
    };

    private final Instant inicio = Instant.now();

    @Autowired
    private Clock clock;

    @Autowired
    private PublicadorEventos publicadorEventos;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private EventoOutboxGateway eventoOutboxGateway;

    @Autowired
    private EventoOutboxRepository eventoOutboxRepository;

    @Test
    void executarComFalhaTest() {
        var laudoId = salvarLaudo("LAB-2026-005001");

        var publicacao = publicador(PUBLICADOR_FORA_DO_AR, Duration.ZERO).executar();
        Assertions.assertEquals(1, publicacao.falhas());

        var evento = eventoDoLaudo(laudoId);

        Assertions.assertEquals(SituacaoEvento.PENDENTE, evento.getSituacao());
        Assertions.assertEquals(1, evento.getTentativas());
        Assertions.assertTrue(evento.getUltimoErro().contains("não confirmou"));
        Assertions.assertEquals(LocalDateTime.ofInstant(inicio, clock.getZone()).plusSeconds(2), evento.getProximaTentativa());
        Assertions.assertNull(evento.getDataPublicacao());

        var antesDaProximaTentativa = publicador(PUBLICADOR_FORA_DO_AR, Duration.ofSeconds(1)).executar();

        Assertions.assertEquals(0, antesDaProximaTentativa.publicados() + antesDaProximaTentativa.falhas());
        Assertions.assertEquals(1, eventoDoLaudo(laudoId).getTentativas());
    }

    @Test
    void executarTresVezesComFalhaTest() {
        var laudoId = salvarLaudo("LAB-2026-005002");

        for (var execucao = 1; execucao <= 3; execucao++) {
            publicador(PUBLICADOR_FORA_DO_AR, Duration.ofMinutes(10L * execucao)).executar();
        }

        var evento = eventoDoLaudo(laudoId);

        Assertions.assertEquals(SituacaoEvento.PENDENTE, evento.getSituacao());
        Assertions.assertEquals(3, evento.getTentativas());
    }

    @Test
    void executarDezVezesComFalhaTest() {
        var laudoId = salvarLaudo("LAB-2026-005003");

        for (var execucao = 1; execucao <= 10; execucao++) {
            publicador(PUBLICADOR_FORA_DO_AR, Duration.ofMinutes(10L * execucao)).executar();
        }

        var evento = eventoDoLaudo(laudoId);

        Assertions.assertEquals(SituacaoEvento.FALHA, evento.getSituacao());
        Assertions.assertEquals(10, evento.getTentativas());
        Assertions.assertNull(evento.getProximaTentativa());
        Assertions.assertNotNull(evento.getUltimoErro());

        var depoisDaFalha = publicador(publicadorEventos, Duration.ofHours(5)).executar();

        Assertions.assertEquals(0, depoisDaFalha.publicados() + depoisDaFalha.falhas());
        Assertions.assertEquals(SituacaoEvento.FALHA, eventoDoLaudo(laudoId).getSituacao());
        Assertions.assertTrue(mensagens("achados.classificados", laudoId.toString()).isEmpty());
    }

    @Test
    void executarComFalhaSeguidaDeSucessoTest() {
        var laudoId = salvarLaudo("LAB-2026-005004");

        publicador(PUBLICADOR_FORA_DO_AR, Duration.ZERO).executar();

        var publicacao = publicador(publicadorEventos, Duration.ofMinutes(10)).executar();
        Assertions.assertEquals(1, publicacao.publicados());

        var evento = eventoDoLaudo(laudoId);

        Assertions.assertEquals(SituacaoEvento.PUBLICADO, evento.getSituacao());
        Assertions.assertEquals(1, evento.getTentativas());
        Assertions.assertNotNull(evento.getDataPublicacao());
        Assertions.assertEquals(1, mensagens("achados.classificados", laudoId.toString()).size());
    }

    private PublicarEventosPendentesUseCase publicador(PublicadorEventos publicador, Duration avanco) {
        return new PublicarEventosPendentesUseCase(Clock.fixed(inicio.plus(avanco), clock.getZone()), publicador, eventoOutboxGateway);
    }

    private UUID salvarLaudo(String protocolo) {
        var laudo = Laudo.receber(
                protocolo,
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                TipoExame.CITOPATOLOGICO,
                ResultadoExame.CITOLOGIA_HSIL,
                LocalDate.now());

        return salvarLaudoUseCase.executar(laudo, LAB_CENTRAL).laudoId();
    }

    private EventoOutboxEntity eventoDoLaudo(UUID laudoId) {
        return buscar(eventoOutboxRepository, evento -> evento.getLaudoId().equals(laudoId));
    }
}