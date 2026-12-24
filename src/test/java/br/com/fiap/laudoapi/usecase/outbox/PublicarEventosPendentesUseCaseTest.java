package br.com.fiap.laudoapi.usecase.outbox;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

@SpringBootTest
class PublicarEventosPendentesUseCaseTest extends AbstractTest {

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private EventoOutboxRepository eventoOutboxRepository;

    @Autowired
    private PublicarEventosPendentesUseCase publicarEventosPendentesUseCase;

    @Test
    void executarTest() {
        var laudoId = salvarLaudoUseCase.executar(laudo("LAB-2026-006001", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5), LAB_CENTRAL).laudoId();
        var payloadGravado = eventoDoLaudo(laudoId).getPayload();

        var publicacao = Assertions.assertDoesNotThrow(() -> publicarEventosPendentesUseCase.executar());
        Assertions.assertEquals(1, publicacao.publicados());
        Assertions.assertEquals(0, publicacao.falhas());

        var mensagens = mensagens("achados.classificados", laudoId.toString());

        Assertions.assertEquals(1, mensagens.size());
        Assertions.assertEquals(laudoId.toString(), mensagens.getFirst().key());
        Assertions.assertEquals("AchadoCritico", new String(mensagens.getFirst().headers().lastHeader("tipo").value(), StandardCharsets.UTF_8));
        Assertions.assertEquals(payloadGravado, mensagens.getFirst().value());
        Assertions.assertNull(mensagens.getFirst().headers().lastHeader("__TypeId__"));

        entityManager.flush();
        entityManager.clear();

        var evento = eventoDoLaudo(laudoId);

        Assertions.assertEquals(SituacaoEvento.PUBLICADO, evento.getSituacao());
        Assertions.assertNotNull(evento.getDataPublicacao());
        Assertions.assertTrue(payloadGravado.contains("700000000000004"));
        Assertions.assertFalse(evento.getPayload().contains("700000000000004"));
        Assertions.assertEquals("***0004", jsonMapper.readTree(evento.getPayload()).get("paciente").get("cns").asString());
        Assertions.assertEquals(laudoId.toString(), jsonMapper.readTree(evento.getPayload()).get("laudoId").asString());
    }

    @Test
    void executarDuasVezesTest() {
        var laudoId = salvarLaudoUseCase.executar(laudo("LAB-2026-006002", TipoExame.ANATOMOPATOLOGICO_MAMA, ResultadoExame.ANATOMOPATOLOGICO_MALIGNO), LAB_CENTRAL).laudoId();

        var primeira = publicarEventosPendentesUseCase.executar();
        var segunda = publicarEventosPendentesUseCase.executar();

        Assertions.assertEquals(1, primeira.publicados());
        Assertions.assertEquals(0, segunda.publicados());
        Assertions.assertEquals(1, mensagens("achados.classificados", laudoId.toString()).size());
    }

    private EventoOutboxEntity eventoDoLaudo(UUID laudoId) {
        return buscar(eventoOutboxRepository, evento -> evento.getLaudoId().equals(laudoId));
    }

    private Laudo laudo(String protocolo, TipoExame tipoExame, ResultadoExame resultado) {
        return Laudo.receber(
                protocolo,
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                tipoExame,
                resultado,
                LocalDate.now());
    }
}