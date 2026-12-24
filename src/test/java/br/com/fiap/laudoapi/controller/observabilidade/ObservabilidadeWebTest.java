package br.com.fiap.laudoapi.controller.observabilidade;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import io.micrometer.core.instrument.MeterRegistry;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ObservabilidadeWebTest extends AbstractControllerTest {

    @Autowired
    private MeterRegistry meterRegistry;

    @Test
    void laudosRecebidosTest() throws Exception {
        var antes = contador("MAMOGRAFIA_RASTREAMENTO", "CRITICO");
        var laudo = Files.readString(Paths.get("exemplos", "laudo-birads5-maria.json"));

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudo))
                .andExpect(status().isAccepted());

        Assertions.assertEquals(antes + 1, contador("MAMOGRAFIA_RASTREAMENTO", "CRITICO"));

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudo))
                .andExpect(status().isOk());

        Assertions.assertEquals(antes + 1, contador("MAMOGRAFIA_RASTREAMENTO", "CRITICO"));
    }

    @Test
    void prometheusSemTokenTest() throws Exception {
        var laudo = Files.readString(Paths.get("exemplos", "laudo-hpv-nao-detectado.json"));

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudo))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("zelo_laudos_recebidos_total{")))
                .andExpect(content().string(Matchers.containsString("tipo_exame=\"DNA_HPV\"")))
                .andExpect(content().string(Matchers.containsString("classificacao=\"ROTINA\"")));
    }

    @Test
    void outboxPendentesTest() throws Exception {
        var antes = meterRegistry.get("zelo.outbox.pendentes").gauge().value();
        var laudo = Files.readString(Paths.get("exemplos", "laudo-birads5-maria.json"));

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(laudo))
                .andExpect(status().isAccepted());

        Assertions.assertEquals(antes + 1, meterRegistry.get("zelo.outbox.pendentes").gauge().value());

        mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("zelo_outbox_pendentes ")));
    }

    private double contador(String tipoExame, String classificacao) {
        var contador = meterRegistry.find("zelo.laudos.recebidos").tag("tipo_exame", tipoExame).tag("classificacao", classificacao).counter();

        return contador == null ? 0 : contador.count();
    }
}