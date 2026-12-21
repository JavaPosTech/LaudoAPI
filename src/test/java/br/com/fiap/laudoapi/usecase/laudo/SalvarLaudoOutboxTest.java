package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@SpringBootTest
class SalvarLaudoOutboxTest extends AbstractTest {

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private EventoOutboxRepository eventoOutboxRepository;

    @Test
    void executarGravaAchadoCriticoNoOutboxTest() {
        var dataResultado = LocalDate.now().minusDays(1);
        var laudoRecebido = salvarLaudoUseCase.executar(laudo("LAB-2026-007001", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, dataResultado), LAB_CENTRAL);

        var eventos = eventosDoLaudo(laudoRecebido.laudoId());

        Assertions.assertEquals(1, eventos.size());

        var evento = eventos.getFirst();

        Assertions.assertEquals(SituacaoEvento.PENDENTE, evento.getSituacao());
        Assertions.assertEquals("AchadoCritico", evento.getTipo());
        Assertions.assertEquals("achados.classificados", evento.getTopico());
        Assertions.assertEquals(laudoRecebido.laudoId().toString(), evento.getChave());
        Assertions.assertEquals(0, evento.getTentativas());
        Assertions.assertNotNull(evento.getDataCriacao());
        Assertions.assertNull(evento.getDataPublicacao());

        var payload = jsonMapper.readTree(evento.getPayload());
        var campos = payload.properties().stream().map(campo -> campo.getKey()).collect(Collectors.toSet());

        Assertions.assertEquals(Set.of("eventoId", "tipo", "versao", "ocorridoEm", "laudoId", "protocolo", "laboratorioCnes", "paciente", "linhaCuidado", "tipoExame", "resultado", "classificacao", "conduta", "prazoMetaDias", "dataResultado", "regraVersao"), campos);
        Assertions.assertEquals(evento.getId().toString(), payload.get("eventoId").asString());
        Assertions.assertEquals("AchadoCritico", payload.get("tipo").asString());
        Assertions.assertEquals(1, payload.get("versao").asInt());
        Assertions.assertTrue(payload.get("ocorridoEm").asString().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}-03:00"), payload.get("ocorridoEm").asString());
        Assertions.assertEquals(laudoRecebido.laudoId().toString(), payload.get("laudoId").asString());
        Assertions.assertEquals("LAB-2026-007001", payload.get("protocolo").asString());
        Assertions.assertEquals("0000002", payload.get("laboratorioCnes").asString());
        Assertions.assertEquals(Set.of("cns", "municipioIbge", "unidadeReferenciaCnes"), payload.get("paciente").properties().stream().map(campo -> campo.getKey()).collect(Collectors.toSet()));
        Assertions.assertEquals("700000000000004", payload.get("paciente").get("cns").asString());
        Assertions.assertEquals("3550308", payload.get("paciente").get("municipioIbge").asString());
        Assertions.assertEquals("0000001", payload.get("paciente").get("unidadeReferenciaCnes").asString());
        Assertions.assertEquals("MAMA", payload.get("linhaCuidado").asString());
        Assertions.assertEquals("MAMOGRAFIA_RASTREAMENTO", payload.get("tipoExame").asString());
        Assertions.assertEquals("BI_RADS_5", payload.get("resultado").asString());
        Assertions.assertEquals("CRITICO", payload.get("classificacao").asString());
        Assertions.assertEquals("Suspeita de câncer: solicitar biópsia.", payload.get("conduta").asString());
        Assertions.assertEquals(7, payload.get("prazoMetaDias").asInt());
        Assertions.assertEquals(dataResultado.toString(), payload.get("dataResultado").asString());
        Assertions.assertEquals(1, payload.get("regraVersao").asInt());
    }

    @Test
    void executarGravaTipoPelaClassificacaoTest() {
        var hsil = salvarLaudoUseCase.executar(laudo("LAB-2026-007002", TipoExame.CITOPATOLOGICO, ResultadoExame.CITOLOGIA_HSIL, LocalDate.now()), LAB_CENTRAL);
        var biRads3 = salvarLaudoUseCase.executar(laudo("LAB-2026-007003", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_3, LocalDate.now()), LAB_CENTRAL);
        var maligno = salvarLaudoUseCase.executar(laudo("LAB-2026-007004", TipoExame.ANATOMOPATOLOGICO_MAMA, ResultadoExame.ANATOMOPATOLOGICO_MALIGNO, LocalDate.now()), LAB_CENTRAL);
        var hpvNaoDetectado = salvarLaudoUseCase.executar(laudo("LAB-2026-007005", TipoExame.DNA_HPV, ResultadoExame.HPV_NAO_DETECTADO, LocalDate.now()), LAB_CENTRAL);
        var benigno = salvarLaudoUseCase.executar(laudo("LAB-2026-007006", TipoExame.ANATOMOPATOLOGICO_COLO, ResultadoExame.ANATOMOPATOLOGICO_BENIGNO, LocalDate.now()), LAB_CENTRAL);
        var semRegra = salvarLaudoUseCase.executar(laudo("LAB-2026-007007", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.of(2025, 12, 31)), LAB_CENTRAL);

        Assertions.assertEquals(List.of("AchadoCritico"), tiposDoLaudo(hsil.laudoId()));
        Assertions.assertEquals(List.of("AchadoAtencao"), tiposDoLaudo(biRads3.laudoId()));
        Assertions.assertEquals(List.of("DiagnosticoConfirmado"), tiposDoLaudo(maligno.laudoId()));
        Assertions.assertTrue(tiposDoLaudo(hpvNaoDetectado.laudoId()).isEmpty());
        Assertions.assertTrue(tiposDoLaudo(benigno.laudoId()).isEmpty());
        Assertions.assertTrue(tiposDoLaudo(semRegra.laudoId()).isEmpty());
    }

    @Test
    void executarComReenvioNaoDuplicaEventoTest() {
        var primeiro = salvarLaudoUseCase.executar(laudo("LAB-2026-007008", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.now()), LAB_CENTRAL);
        var reenvio = salvarLaudoUseCase.executar(laudo("LAB-2026-007008", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.now()), LAB_CENTRAL);

        Assertions.assertTrue(reenvio.reenvio());
        Assertions.assertEquals(primeiro.laudoId(), reenvio.laudoId());
        Assertions.assertEquals(1, eventosDoLaudo(primeiro.laudoId()).size());
    }

    @Test
    void executarGravaPayloadCifradoTest() {
        var laudoRecebido = salvarLaudoUseCase.executar(laudo("LAB-2026-007009", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.now()), LAB_CENTRAL);

        entityManager.flush();

        var payloadGravado = jdbcTemplate.queryForObject("select payload from laudos.evento_outbox where id_laudo = ?", String.class, laudoRecebido.laudoId());

        Assertions.assertFalse(payloadGravado.contains("700000000000004"));
        Assertions.assertFalse(payloadGravado.contains("AchadoCritico"));
        Assertions.assertTrue(eventosDoLaudo(laudoRecebido.laudoId()).getFirst().getPayload().contains("700000000000004"));
    }

    private List<EventoOutboxEntity> eventosDoLaudo(UUID laudoId) {
        return eventoOutboxRepository.findAll()
                .stream()
                .filter(evento -> evento.getLaudoId().equals(laudoId))
                .toList();
    }

    private List<String> tiposDoLaudo(UUID laudoId) {
        return eventosDoLaudo(laudoId).stream().map(EventoOutboxEntity::getTipo).toList();
    }

    private Laudo laudo(String protocolo, TipoExame tipoExame, ResultadoExame resultado, LocalDate dataResultado) {
        return Laudo.receber(
                protocolo,
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                tipoExame,
                resultado,
                dataResultado);
    }
}