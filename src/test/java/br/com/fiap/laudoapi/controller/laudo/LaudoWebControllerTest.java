package br.com.fiap.laudoapi.controller.laudo;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.enums.Papel;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class LaudoWebControllerTest extends AbstractControllerTest {

    private String salvarLaudoRequest;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private LaudoRepository laudoRepository;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarLaudoRequest == null) {
            salvarLaudoRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/laudo/salvarLaudoRequest.json")));
        }
    }

    @Test
    void listarLaudosTest() throws Exception {
        var resposta = mockMvc.perform(get("/v1/laudos").with(ana()).param("unidade", "0000001").param("situacao", "RECEBIDO").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(2))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10))
                .andExpect(jsonPath("$.conteudo.length()").value(2))
                .andExpect(jsonPath("$.conteudo[0].protocolo").value("LAB-2026-000001"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Assertions.assertFalse(resposta.contains("700000000000001"));
        Assertions.assertFalse(resposta.contains("700000000000002"));
    }

    @Test
    void listarLaudosSemResultadoTest() throws Exception {
        mockMvc.perform(get("/v1/laudos").with(bruno()).param("unidade", "0000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0))
                .andExpect(jsonPath("$.tamanho").value(20))
                .andExpect(jsonPath("$.conteudo.length()").value(0));
    }

    @Test
    void listarLaudosComTamanhoInvalidoTest() throws Exception {
        mockMvc.perform(get("/v1/laudos").with(ana()).param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/argumento-invalido"));
    }

    @Test
    void listarLaudosComPeriodoInvertidoTest() throws Exception {
        mockMvc.perform(get("/v1/laudos").with(ana()).param("dataInicio", LocalDate.now().toString()).param("dataFim", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/argumento-invalido"));
    }

    @Test
    void listarLaudosComFiltroInvalidoTest() throws Exception {
        mockMvc.perform(get("/v1/laudos").with(ana()).param("situacao", "XYZ"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].campo").value("situacao"));
    }

    @Test
    void buscarLaudoTest() throws Exception {
        var idLaudo = buscar(laudoRepository, laudo -> laudo.getProtocolo().equals("LAB-2026-000001")).getId();

        var resposta = mockMvc.perform(get("/v1/laudos/" + idLaudo).with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.laudoId").value(idLaudo.toString()))
                .andExpect(jsonPath("$.protocolo").value("LAB-2026-000001"))
                .andExpect(jsonPath("$.linhaCuidado").value("MAMA"))
                .andExpect(jsonPath("$.paciente.cnsMascarado").value("***0001"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Assertions.assertFalse(resposta.contains("700000000000001"));
        Assertions.assertTrue(resposta.contains("***0001"));
    }

    @Test
    void buscarLaudoInexistenteTest() throws Exception {
        mockMvc.perform(get("/v1/laudos/" + UUID.randomUUID()).with(ana()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Laudo Não Encontrado!"))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/laudo-nao-encontrado"));
    }

    @Test
    void buscarLaudoComIdInvalidoTest() throws Exception {
        mockMvc.perform(get("/v1/laudos/abc").with(ana()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/parametro-invalido"));
    }

    @Test
    void salvarLaudoTest() throws Exception {
        testPostAccepted("/v1/laudos", salvarLaudoRequest.formatted(LocalDate.now().minusDays(1)), laboratorio());
    }

    @Test
    void salvarLaudoClassificadoTest() throws Exception {
        mockMvc.perform(post("/v1/laudos").with(laboratorio())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(salvarLaudoRequest.formatted(LocalDate.now().minusDays(1))))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.laudoId").exists())
                .andExpect(jsonPath("$.situacao").value("CLASSIFICADO"))
                .andExpect(jsonPath("$.classificacao").value("CRITICO"));
    }

    @Test
    void salvarLaudoReenvioTest() throws Exception {
        var request = salvarLaudoRequest.formatted(LocalDate.now().minusDays(1));

        var primeiraResposta = mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.reenvio").value(false))
                .andReturn()
                .getResponse()
                .getContentAsString();

        var idLaudo = primeiraResposta.replaceAll(".*\"laudoId\":\"([^\"]+)\".*", "$1");

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.laudoId").value(idLaudo))
                .andExpect(jsonPath("$.situacao").value("CLASSIFICADO"))
                .andExpect(jsonPath("$.classificacao").value("CRITICO"))
                .andExpect(jsonPath("$.reenvio").value(true));

        Assertions.assertEquals(1, laudoRepository.findAll().stream().filter(laudo -> laudo.getProtocolo().equals("LAB-2026-009999")).count());
    }

    @Test
    void salvarLaudoComDadosDiferentesTest() throws Exception {
        var request = salvarLaudoRequest.formatted(LocalDate.now().minusDays(1));

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(request.replace("BI_RADS_5", "BI_RADS_4")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/laudo-ja-recebido"))
                .andExpect(jsonPath("$.detail").value("O protocolo LAB-2026-009999 do laboratório 0000002 já foi recebido com dados diferentes!"));
    }

    @Test
    void salvarLaudoDeOutroLaboratorioTest() throws Exception {
        var request = salvarLaudoRequest.formatted(LocalDate.now().minusDays(1))
                .replace("LAB-2026-009999", "LAB-2026-000001")
                .replace("\"laboratorioCnes\": \"0000002\"", "\"laboratorioCnes\": \"0000003\"");

        mockMvc.perform(post("/v1/laudos").with(token(new UsuarioAutenticado("lab.norte", Papel.LABORATORIO, "0000003", "3550308"))).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.reenvio").value(false));
    }

    @Test
    void salvarLaudoComCnsCifradoTest() throws Exception {
        var resposta = mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(salvarLaudoRequest.formatted(LocalDate.now().minusDays(1))))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var idLaudo = resposta.replaceAll(".*\"laudoId\":\"([^\"]+)\".*", "$1");

        entityManager.flush();

        var gravado = jdbcTemplate.queryForMap("select paciente_cns, paciente_cns_hash from laudos.laudo where id = ?::uuid", idLaudo);

        Assertions.assertFalse(gravado.get("paciente_cns").toString().contains("700000000000003"));
        Assertions.assertTrue(gravado.get("paciente_cns_hash").toString().matches("[0-9a-f]{64}"));
        Assertions.assertTrue(jdbcTemplate.queryForList("select paciente_cns from laudos.laudo", String.class).stream().noneMatch(cns -> cns.matches("\\d{15}")));
        Assertions.assertEquals(0, jdbcTemplate.queryForObject("select count(*) from laudos.laudo where paciente_cns_hash is null", Integer.class));

        var consulta = mockMvc.perform(get("/v1/laudos/" + idLaudo).with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paciente.cnsMascarado").value("***0003"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Assertions.assertFalse(consulta.contains("700000000000003"));
    }

    @Test
    void salvarLaudoComResultadoIncompativelTest() throws Exception {
        var request = salvarLaudoRequest.formatted(LocalDate.now().minusDays(1)).replace("MAMOGRAFIA_RASTREAMENTO", "DNA_HPV");

        mockMvc.perform(post("/v1/laudos").with(laboratorio())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/argumento-invalido"));
    }
}