package br.com.fiap.laudoapi.controller.outbox;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OutboxWebControllerTest extends AbstractControllerTest {

    @Test
    void salvarReprocessamentoTest() throws Exception {
        mockMvc.perform(post("/v1/admin/outbox/reprocessar").with(gestor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reprocessados").value(0));
    }

    @Test
    void salvarReprocessamentoSemSerGestorTest() throws Exception {
        mockMvc.perform(post("/v1/admin/outbox/reprocessar").with(laboratorio()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/acesso-negado"));
    }

    @Test
    void salvarReprocessamentoSemTokenTest() throws Exception {
        mockMvc.perform(post("/v1/admin/outbox/reprocessar"))
                .andExpect(status().isUnauthorized());
    }
}