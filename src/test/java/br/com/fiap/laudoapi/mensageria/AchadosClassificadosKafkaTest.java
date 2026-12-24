package br.com.fiap.laudoapi.mensageria;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AchadosClassificadosKafkaTest extends AbstractControllerTest {

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private PublicarEventosPendentesUseCase publicarEventosPendentesUseCase;

    @Test
    void salvarLaudoBiRads5PublicaAchadoCriticoTest() throws Exception {
        var laudoId = enviar("laudo-birads5-maria.json", 202);

        publicarEventosPendentesUseCase.executar();

        var mensagens = mensagens("achados.classificados", laudoId);

        Assertions.assertEquals(1, mensagens.size());
        Assertions.assertEquals("AchadoCritico", tipo(mensagens.getFirst()));

        var corpo = jsonMapper.readTree(mensagens.getFirst().value());

        Assertions.assertEquals(Set.of("eventoId", "tipo", "versao", "ocorridoEm", "laudoId", "protocolo", "laboratorioCnes", "paciente", "linhaCuidado", "tipoExame", "resultado", "classificacao", "conduta", "prazoMetaDias", "dataResultado", "regraVersao"), corpo.properties().stream().map(campo -> campo.getKey()).collect(Collectors.toSet()));
        Assertions.assertEquals("AchadoCritico", corpo.get("tipo").asString());
        Assertions.assertEquals(1, corpo.get("versao").asInt());
        Assertions.assertEquals(laudoId, corpo.get("laudoId").asString());
        Assertions.assertEquals("LAB-2026-000123", corpo.get("protocolo").asString());
        Assertions.assertEquals("0000002", corpo.get("laboratorioCnes").asString());
        Assertions.assertEquals("700000000000003", corpo.get("paciente").get("cns").asString());
        Assertions.assertEquals("3550308", corpo.get("paciente").get("municipioIbge").asString());
        Assertions.assertEquals("0000001", corpo.get("paciente").get("unidadeReferenciaCnes").asString());
        Assertions.assertEquals("MAMA", corpo.get("linhaCuidado").asString());
        Assertions.assertEquals("MAMOGRAFIA_RASTREAMENTO", corpo.get("tipoExame").asString());
        Assertions.assertEquals("BI_RADS_5", corpo.get("resultado").asString());
        Assertions.assertEquals("CRITICO", corpo.get("classificacao").asString());
        Assertions.assertEquals("Suspeita de câncer: solicitar biópsia.", corpo.get("conduta").asString());
        Assertions.assertEquals(7, corpo.get("prazoMetaDias").asInt());
        Assertions.assertEquals("2026-12-01", corpo.get("dataResultado").asString());
        Assertions.assertEquals(1, corpo.get("regraVersao").asInt());
        Assertions.assertTrue(corpo.get("ocorridoEm").asString().endsWith("-03:00"));
    }

    @Test
    void salvarLaudoHpvNaoDetectadoNaoPublicaTest() throws Exception {
        var laudoId = enviar("laudo-hpv-nao-detectado.json", 202);

        publicarEventosPendentesUseCase.executar();

        Assertions.assertTrue(mensagens("achados.classificados", laudoId).isEmpty());
    }

    @Test
    void salvarLaudoReenvioPublicaUmaVezTest() throws Exception {
        var laudoId = enviar("laudo-birads5-maria.json", 202);

        publicarEventosPendentesUseCase.executar();

        Assertions.assertEquals(laudoId, enviar("laudo-birads5-maria.json", 200));

        publicarEventosPendentesUseCase.executar();

        Assertions.assertEquals(1, mensagens("achados.classificados", laudoId).size());
    }

    @Test
    void salvarLaudoAnatomopatologicoMalignoPublicaDiagnosticoTest() throws Exception {
        var laudoId = enviar("laudo-anatomopatologico-maligno-maria.json", 202);

        publicarEventosPendentesUseCase.executar();

        var mensagens = mensagens("achados.classificados", laudoId);

        Assertions.assertEquals(1, mensagens.size());
        Assertions.assertEquals("DiagnosticoConfirmado", tipo(mensagens.getFirst()));
        Assertions.assertEquals("DIAGNOSTICO", jsonMapper.readTree(mensagens.getFirst().value()).get("classificacao").asString());
    }

    private String enviar(String exemplo, int statusEsperado) throws Exception {
        var corpo = Files.readString(Paths.get("exemplos", exemplo));

        var resposta = mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().is(statusEsperado))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return jsonMapper.readTree(resposta).get("laudoId").asString();
    }

    private String tipo(ConsumerRecord<String, String> mensagem) {
        return new String(mensagem.headers().lastHeader("tipo").value(), StandardCharsets.UTF_8);
    }
}