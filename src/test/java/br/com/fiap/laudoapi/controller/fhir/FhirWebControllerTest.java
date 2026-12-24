package br.com.fiap.laudoapi.controller.fhir;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FhirWebControllerTest extends AbstractControllerTest {

    private String salvarDiagnosticReportRequest;

    @Autowired
    private LaudoRepository laudoRepository;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarDiagnosticReportRequest == null) {
            salvarDiagnosticReportRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/fhir/salvarDiagnosticReportRequest.json")));
        }
    }

    @Test
    void salvarDiagnosticReportTest() throws Exception {
        var corpo = salvarDiagnosticReportRequest.formatted("700000000000004", "LAB-2026-003001", "final");

        mockMvc.perform(diagnosticReport(corpo).with(laboratorio()))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.situacao").value("CLASSIFICADO"))
                .andExpect(jsonPath("$.classificacao").value("CRITICO"))
                .andExpect(jsonPath("$.reenvio").value(false));

        var laudo = buscar(laudoRepository, gravado -> gravado.getProtocolo().equals("LAB-2026-003001"));

        Assertions.assertEquals("0000002", laudo.getLaboratorioCnes());
        Assertions.assertEquals("700000000000004", laudo.getPacienteCns());
        Assertions.assertEquals("3550308", laudo.getMunicipioIbge());
        Assertions.assertEquals("0000001", laudo.getUnidadeReferenciaCnes());
        Assertions.assertEquals("2026-12-20", laudo.getDataResultado().toString());

        mockMvc.perform(diagnosticReport(corpo).with(laboratorio()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reenvio").value(true));
    }

    @Test
    void salvarDiagnosticReportPreliminarTest() throws Exception {
        mockMvc.perform(diagnosticReport(salvarDiagnosticReportRequest.formatted("700000000000004", "LAB-2026-003002", "preliminary")).with(laboratorio()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Só é possível receber DiagnosticReport com status final!"));
    }

    @Test
    void salvarDiagnosticReportComCnsInvalidoTest() throws Exception {
        mockMvc.perform(diagnosticReport(salvarDiagnosticReportRequest.formatted("7000", "LAB-2026-003003", "final")).with(laboratorio()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/erro-de-validacao"))
                .andExpect(jsonPath("$.errors[0].campo").value("paciente.cns"))
                .andExpect(jsonPath("$.errors[0].mensagem").value("O CNS do paciente deve ter 15 dígitos!"));
    }

    @Test
    void salvarDiagnosticReportComOutroRecursoTest() throws Exception {
        mockMvc.perform(diagnosticReport("{ \"resourceType\": \"Patient\", \"id\": \"paciente\" }").with(laboratorio()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/recurso-fhir-invalido"));
    }

    @Test
    void salvarDiagnosticReportComElementoDesconhecidoTest() throws Exception {
        var corpo = salvarDiagnosticReportRequest.formatted("700000000000004", "LAB-2026-003004", "final").replace("\"status\":", "\"campoInventado\": true, \"status\":");

        mockMvc.perform(diagnosticReport(corpo).with(laboratorio()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("/LaudoAPI/problems/recurso-fhir-invalido"));
    }

    @Test
    void salvarDiagnosticReportDeOutroLaboratorioTest() throws Exception {
        var corpo = salvarDiagnosticReportRequest.formatted("700000000000004", "LAB-2026-003005", "final").replace("\"value\": \"0000002\"", "\"value\": \"0000003\"");

        mockMvc.perform(diagnosticReport(corpo).with(laboratorio()))
                .andExpect(status().isForbidden());
    }

    @Test
    void salvarDiagnosticReportSemSerLaboratorioTest() throws Exception {
        mockMvc.perform(diagnosticReport(salvarDiagnosticReportRequest.formatted("700000000000004", "LAB-2026-003006", "final")).with(ana()))
                .andExpect(status().isForbidden());
    }

    private MockHttpServletRequestBuilder diagnosticReport(String corpo) {
        return post("/fhir/DiagnosticReport")
                .contentType(MediaType.parseMediaType("application/fhir+json"))
                .content(corpo);
    }
}