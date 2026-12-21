package br.com.fiap.laudoapi.controller.regra;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RegraWebControllerTest extends AbstractControllerTest {

    private String salvarVersaoRegrasRequest;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarVersaoRegrasRequest == null) {
            salvarVersaoRegrasRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/regra/salvarVersaoRegrasRequest.json")));
        }
    }

    @Test
    void listarRegrasTest() throws Exception {
        mockMvc.perform(get("/v1/regras").with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(26))
                .andExpect(jsonPath("$[0].versao").value(1))
                .andExpect(jsonPath("$[0].linhaCuidado").exists());
    }

    @Test
    void listarRegrasAntesDaVigenciaTest() throws Exception {
        mockMvc.perform(get("/v1/regras").with(ana()).param("data", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listarRegrasComDataInvalidaTest() throws Exception {
        mockMvc.perform(get("/v1/regras").with(ana()).param("data", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/parametro-invalido"));
    }

    @Test
    void salvarVersaoRegrasTest() throws Exception {
        var amanha = LocalDate.now().plusDays(1);

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(versao(amanha, "MAMOGRAFIA_RASTREAMENTO", "BI_RADS_3")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v1/regras?data=" + amanha))
                .andExpect(jsonPath("$.versao").value(2))
                .andExpect(jsonPath("$.vigenteDesde").value(amanha.toString()))
                .andExpect(jsonPath("$.totalRegras").value(26))
                .andExpect(jsonPath("$.alteradas").value(1));

        mockMvc.perform(get("/v1/regras").with(ana()).param("data", amanha.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(26))
                .andExpect(jsonPath("$[*].versao", Matchers.everyItem(Matchers.is(2))))
                .andExpect(jsonPath("$[?(@.tipoExame == 'MAMOGRAFIA_RASTREAMENTO' && @.resultado == 'BI_RADS_3')].classificacao", Matchers.contains("CRITICO")))
                .andExpect(jsonPath("$[?(@.tipoExame == 'MAMOGRAFIA_DIAGNOSTICA' && @.resultado == 'BI_RADS_3')].classificacao", Matchers.contains("ATENCAO")));

        mockMvc.perform(get("/v1/regras").with(ana()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(26))
                .andExpect(jsonPath("$[*].versao", Matchers.everyItem(Matchers.is(1))))
                .andExpect(jsonPath("$[*].vigenteAte", Matchers.everyItem(Matchers.is(LocalDate.now().toString()))))
                .andExpect(jsonPath("$[?(@.tipoExame == 'MAMOGRAFIA_RASTREAMENTO' && @.resultado == 'BI_RADS_3')].classificacao", Matchers.contains("ATENCAO")));
    }

    @Test
    void salvarVersaoRegrasComVersaoFuturaTest() throws Exception {
        var amanha = LocalDate.now().plusDays(1);

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(versao(amanha, "MAMOGRAFIA_RASTREAMENTO", "BI_RADS_3")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(versao(amanha.plusDays(1), "MAMOGRAFIA_RASTREAMENTO", "BI_RADS_0")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/versao-futura-ja-existe"));
    }

    @Test
    void salvarVersaoRegrasNoPassadoTest() throws Exception {
        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(versao(LocalDate.now().minusDays(1), "MAMOGRAFIA_RASTREAMENTO", "BI_RADS_3")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/argumento-invalido"));
    }

    @Test
    void salvarVersaoRegrasComParIncompativelTest() throws Exception {
        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(versao(LocalDate.now().plusDays(1), "DNA_HPV", "BI_RADS_5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("O resultado BI_RADS_5 não é válido para o exame DNA_HPV!"));
    }

    @Test
    void salvarVersaoRegrasComCombinacaoRepetidaTest() throws Exception {
        var request = """
                {
                  "vigenteDesde": "%s",
                  "alteracoes": [
                    { "tipoExame": "DNA_HPV", "resultado": "HPV_OUTROS_DETECTADO", "classificacao": "CRITICO", "conduta": "Encaminhar para colposcopia.", "prazoMetaDias": 7 },
                    { "tipoExame": "DNA_HPV", "resultado": "HPV_OUTROS_DETECTADO", "classificacao": "ATENCAO", "conduta": "Citologia reflexa.", "prazoMetaDias": 30 }
                  ]
                }
                """.formatted(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/argumento-invalido"));
    }

    @Test
    void salvarVersaoRegrasSemAlteracoesTest() throws Exception {
        var request = "{ \"vigenteDesde\": \"%s\", \"alteracoes\": [] }".formatted(LocalDate.now().plusDays(1));

        mockMvc.perform(post("/v1/regras/versoes").with(gestor()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].campo").value("alteracoes"));
    }

    private String versao(LocalDate vigenteDesde, String tipoExame, String resultado) {
        return salvarVersaoRegrasRequest.formatted(vigenteDesde, tipoExame, resultado);
    }
}