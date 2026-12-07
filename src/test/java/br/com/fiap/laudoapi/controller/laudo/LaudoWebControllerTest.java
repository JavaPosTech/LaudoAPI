package br.com.fiap.laudoapi.controller.laudo;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;

@SpringBootTest
class LaudoWebControllerTest extends AbstractControllerTest {

    private String salvarLaudoRequest;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarLaudoRequest == null) {
            salvarLaudoRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/laudo/salvarLaudoRequest.json")));
        }
    }

    @Test
    void salvarLaudoTest() throws Exception {
        testPostAccepted("/v1/laudos", salvarLaudoRequest.formatted(LocalDate.now().minusDays(1)));
    }
}