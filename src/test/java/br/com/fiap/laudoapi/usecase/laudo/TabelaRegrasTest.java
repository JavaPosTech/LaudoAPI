package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractControllerTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.database.repository.regra.RegraClassificacaoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class TabelaRegrasTest extends AbstractControllerTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private RegraClassificacaoRepository regraClassificacaoRepository;

    @ParameterizedTest(name = "{0} com {1} sai {2}")
    @CsvSource(delimiter = '|', textBlock = """
            DNA_HPV                 | HPV_NAO_DETECTADO         | ROTINA      |    | Não abre jornada. Próximo rastreamento em 5 anos.
            DNA_HPV                 | HPV_16_18_DETECTADO       | CRITICO     | 7  | Encaminhar para colposcopia.
            DNA_HPV                 | HPV_OUTROS_DETECTADO      | ATENCAO     | 30 | Citologia reflexa.
            CITOPATOLOGICO          | CITOLOGIA_NEGATIVA        | ROTINA      |    | Seguir o rastreamento de rotina.
            CITOPATOLOGICO          | CITOLOGIA_ASC_US          | ATENCAO     | 30 | Repetir a citologia no intervalo do protocolo
            CITOPATOLOGICO          | CITOLOGIA_LSIL            | ATENCAO     | 30 | Repetir a citologia no intervalo do protocolo
            CITOPATOLOGICO          | CITOLOGIA_ASC_H           | CRITICO     | 7  | Encaminhar para colposcopia.
            CITOPATOLOGICO          | CITOLOGIA_AGC             | CRITICO     | 7  | Encaminhar para colposcopia.
            CITOPATOLOGICO          | CITOLOGIA_HSIL            | CRITICO     | 7  | Encaminhar para colposcopia.
            CITOPATOLOGICO          | CITOLOGIA_CARCINOMA       | CRITICO     | 7  | Encaminhar para colposcopia.
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_0                 | ATENCAO     | 30 | Exame complementar
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_1                 | ROTINA      |    | Seguir o rastreamento de rotina.
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_2                 | ROTINA      |    | Seguir o rastreamento de rotina.
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_3                 | ATENCAO     | 30 | Controle radiológico em 6 meses.
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_4                 | CRITICO     | 7  | Suspeita de câncer: solicitar biópsia.
            MAMOGRAFIA_RASTREAMENTO | BI_RADS_5                 | CRITICO     | 7  | Suspeita de câncer: solicitar biópsia.
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_0                 | ATENCAO     | 30 | Exame complementar
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_1                 | ROTINA      |    | Seguir o rastreamento de rotina.
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_2                 | ROTINA      |    | Seguir o rastreamento de rotina.
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_3                 | ATENCAO     | 30 | Controle radiológico em 6 meses.
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_4                 | CRITICO     | 7  | Suspeita de câncer: solicitar biópsia.
            MAMOGRAFIA_DIAGNOSTICA  | BI_RADS_5                 | CRITICO     | 7  | Suspeita de câncer: solicitar biópsia.
            ANATOMOPATOLOGICO_COLO  | ANATOMOPATOLOGICO_BENIGNO | ROTINA      |    | Câncer descartado: encerra a investigação.
            ANATOMOPATOLOGICO_COLO  | ANATOMOPATOLOGICO_MALIGNO | DIAGNOSTICO | 7  | Diagnóstico confirmado: inicia o relógio dos 60 dias
            ANATOMOPATOLOGICO_MAMA  | ANATOMOPATOLOGICO_BENIGNO | ROTINA      |    | Câncer descartado: encerra a investigação.
            ANATOMOPATOLOGICO_MAMA  | ANATOMOPATOLOGICO_MALIGNO | DIAGNOSTICO | 7  | Diagnóstico confirmado: inicia o relógio dos 60 dias
            """)
    void executarTest(TipoExame tipoExame, ResultadoExame resultado, Classificacao classificacaoEsperada, Integer prazoEsperado, String inicioConduta) {
        var laudo = laudo("TAB-" + tipoExame + "-" + resultado, tipoExame, resultado, LocalDate.now());

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        var laudoGravado = laudoRepository.findById(laudoRecebido.laudoId()).orElseThrow();
        var regra = regraClassificacaoRepository.findById(laudoGravado.getRegraId()).orElseThrow();

        Assertions.assertEquals(SituacaoLaudo.CLASSIFICADO, laudoGravado.getSituacao());
        Assertions.assertEquals(classificacaoEsperada, laudoGravado.getClassificacao());
        Assertions.assertTrue(laudoGravado.getConduta().startsWith(inicioConduta), laudoGravado.getConduta());
        Assertions.assertEquals(tipoExame, regra.getTipoExame());
        Assertions.assertEquals(resultado, regra.getResultado());
        Assertions.assertEquals(prazoEsperado, regra.getPrazoMetaDias());
        Assertions.assertEquals(1, regra.getVersao());
    }

    @Test
    void tabelaCompletaTest() {
        Assertions.assertEquals(26, regraClassificacaoRepository.findVigentesEm(LocalDate.now()).size());
    }

    @Test
    void executarSemRegraVigenteTest() {
        var laudo = laudo("TAB-SEM-REGRA", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.of(2025, 12, 31));

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        var laudoGravado = laudoRepository.findById(laudoRecebido.laudoId()).orElseThrow();

        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudoGravado.getSituacao());
        Assertions.assertNull(laudoGravado.getClassificacao());
        Assertions.assertNull(laudoGravado.getConduta());
        Assertions.assertNull(laudoGravado.getRegraId());
    }

    @Test
    void salvarLaudoComTipoEResultadoIncompativeisTest() throws Exception {
        var request = """
                {
                  "protocolo": "TAB-INCOMPATIVEL",
                  "laboratorioCnes": "0000002",
                  "paciente": { "cns": "700000000000004", "municipioIbge": "3550308", "unidadeReferenciaCnes": "0000001" },
                  "tipoExame": "DNA_HPV",
                  "resultado": "BI_RADS_5",
                  "dataResultado": "%s"
                }
                """.formatted(LocalDate.now());

        mockMvc.perform(post("/v1/laudos").with(laboratorio()).contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("O resultado BI_RADS_5 não é válido para o exame DNA_HPV!"));

        Assertions.assertTrue(laudoRepository.findByLaboratorioCnesAndProtocolo("0000002", "TAB-INCOMPATIVEL").isEmpty());
    }

    private Laudo laudo(String protocolo, TipoExame tipoExame, ResultadoExame resultado, LocalDate dataResultado) {
        return Laudo.receber(
                protocolo,
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                tipoExame,
                resultado,
                dataResultado);
    }
}