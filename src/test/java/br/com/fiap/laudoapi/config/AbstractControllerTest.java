package br.com.fiap.laudoapi.config;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(value = TestDataBaseConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@EmbeddedKafka(partitions = 1, topics = {"achados.classificados"})
public abstract class AbstractControllerTest extends AbstractTest {

    @Autowired
    protected MockMvc mockMvc;

    protected RequestPostProcessor token(UsuarioAutenticado usuario) {
        return jwt()
                .jwt(token -> {
                    token.subject(usuario.login())
                            .issuer("http://gatewayapi:9100")
                            .claim("papel", usuario.papel().name())
                            .claim("municipioIbge", usuario.municipioIbge());

                    if (usuario.cnes() != null) {
                        token.claim("cnes", usuario.cnes());
                    }
                })
                .authorities(new SimpleGrantedAuthority("ROLE_" + usuario.papel().name()));
    }

    protected RequestPostProcessor laboratorio() {
        return token(LAB_CENTRAL);
    }

    protected RequestPostProcessor ana() {
        return token(ANA_ENFERMEIRA);
    }

    protected RequestPostProcessor bruno() {
        return token(BRUNO_ENFERMEIRO);
    }

    protected RequestPostProcessor navegador() {
        return token(CARLOS_NAVEGADOR);
    }

    protected RequestPostProcessor gestor() {
        return token(LUCIA_GESTORA);
    }

    protected void testGet(String url, RequestPostProcessor token) throws Exception {
        mockMvc.perform(get(url).with(token))
                .andExpect(status().isOk());
    }

    protected void testPost(String url, String requestBody, RequestPostProcessor token) throws Exception {
        mockMvc.perform(post(url)
                        .with(token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());
    }

    protected void testPostAccepted(String url, String requestBody, RequestPostProcessor token) throws Exception {
        mockMvc.perform(post(url)
                        .with(token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isAccepted());
    }

    protected void testPut(String url, String requestBody, RequestPostProcessor token) throws Exception {
        mockMvc.perform(put(url)
                        .with(token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());
    }

    protected void testDelete(String url, RequestPostProcessor token) throws Exception {
        mockMvc.perform(delete(url).with(token))
                .andExpect(status().isNoContent());
    }
}