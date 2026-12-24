package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class SalvarLaudoUseCaseTest extends AbstractTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Test
    void executarTest() {
        var laudo = laudo("LAB-2026-008888", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.now().minusDays(1));

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        Assertions.assertEquals(SituacaoLaudo.CLASSIFICADO, laudoRecebido.situacao());
        Assertions.assertEquals(Classificacao.CRITICO, laudoRecebido.classificacao());
        Assertions.assertFalse(laudoRecebido.reenvio());

        var laudoGravado = laudoRepository.findById(laudoRecebido.laudoId()).orElseThrow();

        Assertions.assertEquals(SituacaoLaudo.CLASSIFICADO, laudoGravado.getSituacao());
        Assertions.assertEquals(Classificacao.CRITICO, laudoGravado.getClassificacao());
        Assertions.assertEquals("Suspeita de câncer: solicitar biópsia.", laudoGravado.getConduta());
        Assertions.assertNotNull(laudoGravado.getRegraId());
        Assertions.assertNotNull(laudoGravado.getDataClassificacao());
    }

    @Test
    void executarComResultadoDeRotinaTest() {
        var laudo = laudo("LAB-2026-008889", TipoExame.DNA_HPV, ResultadoExame.HPV_NAO_DETECTADO, LocalDate.now().minusDays(1));

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        Assertions.assertEquals(SituacaoLaudo.CLASSIFICADO, laudoRecebido.situacao());
        Assertions.assertEquals(Classificacao.ROTINA, laudoRecebido.classificacao());
    }

    @Test
    void executarSemRegraVigenteTest() {
        var laudo = laudo("LAB-2026-008890", TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.of(2025, 12, 31));

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudoRecebido.situacao());
        Assertions.assertNull(laudoRecebido.classificacao());

        var laudoGravado = laudoRepository.findById(laudoRecebido.laudoId()).orElseThrow();

        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudoGravado.getSituacao());
        Assertions.assertNull(laudoGravado.getClassificacao());
        Assertions.assertNull(laudoGravado.getConduta());
        Assertions.assertNull(laudoGravado.getRegraId());
    }

    @Test
    void executarComReenvioTest() {
        var laudoGravado = buscar(laudoRepository, laudo -> laudo.getProtocolo().equals("LAB-2026-000001"));
        var totalLaudos = laudoRepository.count();
        var laudo = Laudo.receber(
                "LAB-2026-000001",
                "0000002",
                new Paciente("700000000000001", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                laudoGravado.getDataResultado());

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        Assertions.assertTrue(laudoRecebido.reenvio());
        Assertions.assertEquals(laudoGravado.getId(), laudoRecebido.laudoId());
        Assertions.assertEquals(totalLaudos, laudoRepository.count());
    }

    @Test
    void executarComLaudoJaRecebidoTest() {
        var laudo = Laudo.receber(
                "LAB-2026-000001",
                "0000002",
                new Paciente("700000000000001", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_4,
                LocalDate.now().minusDays(3));

        var excecao = Assertions.assertThrows(LaudoJaRecebidoException.class, () -> salvarLaudoUseCase.executar(laudo, LAB_CENTRAL));
        Assertions.assertEquals("O protocolo LAB-2026-000001 do laboratório 0000002 já foi recebido com dados diferentes!", excecao.getMessage());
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