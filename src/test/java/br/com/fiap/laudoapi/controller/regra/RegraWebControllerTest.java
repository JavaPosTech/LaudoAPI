package br.com.fiap.laudoapi.controller.regra;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class RegraWebControllerTest extends AbstractControllerTest {

    @Test
    void listarRegrasTest() throws Exception {
        mockMvc.perform(get("/v1/regras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(26))
                .andExpect(jsonPath("$[0].versao").value(1))
                .andExpect(jsonPath("$[0].linhaCuidado").exists());
    }

    @Test
    void listarRegrasAntesDaVigenciaTest() throws Exception {
        mockMvc.perform(get("/v1/regras").param("data", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listarRegrasComDataInvalidaTest() throws Exception {
        mockMvc.perform(get("/v1/regras").param("data", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/parametro-invalido"));
    }
}