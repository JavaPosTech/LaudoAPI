package br.com.fiap.laudoapi.controller.seguranca;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.enums.Papel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class SegurancaWebTest extends AbstractControllerTest {

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void salvarLaudoSemTokenTest() throws Exception {
        mockMvc.perform(post("/v1/laudos").contentType(MediaType.APPLICATION_JSON).content(laudoDaMaria()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Não Autenticado!"))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/nao-autenticado"))
                .andExpect(jsonPath("$.instance").value("/v1/laudos"));
    }

    @Test
    void salvarLaudoComPapelSemPermissaoTest() throws Exception {
        mockMvc.perform(post("/v1/laudos").with(ana()).contentType(MediaType.APPLICATION_JSON).content(laudoDaMaria()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/acesso-negado"));
    }

    @Test
    void salvarLaudoComLaboratorioTest() throws Exception {
        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudoDaMaria()))
                .andExpect(status().isAccepted());
    }

    @Test
    void salvarLaudoComCnesDeOutroLaboratorioTest() throws Exception {
        var outroLaboratorio = new UsuarioAutenticado("lab.norte", Papel.LABORATORIO, "0000003", "3550308");

        mockMvc.perform(post("/v1/laudos").with(token(outroLaboratorio)).contentType(MediaType.APPLICATION_JSON).content(laudoDaMaria()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/acesso-negado"));
    }

    @Test
    void buscarLaudoPorUnidadeTest() throws Exception {
        var laudoId = salvarLaudoDaMaria();

        mockMvc.perform(get("/v1/laudos/" + laudoId).with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paciente.cnsMascarado").value("***0003"));

        mockMvc.perform(get("/v1/laudos/" + laudoId).with(bruno()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/acesso-negado"));
    }

    @Test
    void listarLaudosPorUnidadeTest() throws Exception {
        var laudoId = salvarLaudoDaMaria();

        mockMvc.perform(get("/v1/laudos").with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[?(@.laudoId == '" + laudoId + "')]").isNotEmpty());

        mockMvc.perform(get("/v1/laudos").with(bruno()).param("unidade", "0000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0))
                .andExpect(jsonPath("$.conteudo[?(@.laudoId == '" + laudoId + "')]").isEmpty());
    }

    @Test
    void buscarLaudoPorMunicipioTest() throws Exception {
        var laudoId = salvarLaudoDaMaria();
        var navegadorDoRio = new UsuarioAutenticado("navegador.rio", Papel.NAVEGADOR, null, "3304557");

        mockMvc.perform(get("/v1/laudos/" + laudoId).with(navegador()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/laudos/" + laudoId).with(token(navegadorDoRio)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/v1/laudos").with(token(navegadorDoRio)).param("municipio", "3550308"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));
    }

    @Test
    void listarLaudosDoLaboratorioTest() throws Exception {
        var outroLaboratorio = new UsuarioAutenticado("lab.norte", Papel.LABORATORIO, "0000003", "3550308");

        mockMvc.perform(get("/v1/laudos").with(laboratorio()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(2));

        mockMvc.perform(get("/v1/laudos").with(token(outroLaboratorio)).param("laboratorio", "0000002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(0));
    }

    @Test
    void listarLaudosComGestorTest() throws Exception {
        mockMvc.perform(get("/v1/laudos").with(gestor()))
                .andExpect(status().isForbidden());
    }

    @Test
    void rotasDeNegocioSemTokenTest() throws Exception {
        mockMvc.perform(get("/v1/laudos"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/v1/regras"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/v1/regras/versoes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarRegrasComQualquerPapelTest() throws Exception {
        for (var token : List.of(laboratorio(), ana(), navegador(), gestor())) {
            mockMvc.perform(get("/v1/regras").with(token))
                    .andExpect(status().isOk());
        }
    }

    @Test
    void salvarVersaoRegrasSoComGestorTest() throws Exception {
        var request = """
                { "vigenteDesde": "%s", "alteracoes": [ { "tipoExame": "MAMOGRAFIA_RASTREAMENTO", "resultado": "BI_RADS_3", "classificacao": "CRITICO", "conduta": "Suspeita de câncer: solicitar biópsia.", "prazoMetaDias": 7 } ] }
                """.formatted(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/v1/regras/versoes").with(ana()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());
    }

    @Test
    void healthSemTokenTest() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void swaggerSemTokenTest() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"));
    }

    private String laudoDaMaria() throws Exception {
        return Files.readString(Paths.get("exemplos", "laudo-birads5-maria.json"));
    }

    private String salvarLaudoDaMaria() throws Exception {
        var resposta = mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudoDaMaria()))
                .andExpect(status().isAccepted())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return jsonMapper.readTree(resposta).get("laudoId").asString();
    }
}