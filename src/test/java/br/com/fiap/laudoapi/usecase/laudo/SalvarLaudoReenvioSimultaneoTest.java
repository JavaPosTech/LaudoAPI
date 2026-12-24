package br.com.fiap.laudoapi.usecase.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.core.gateway.metrica.MetricasLaudo;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@SpringBootTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SalvarLaudoReenvioSimultaneoTest extends AbstractTest {

    @Autowired
    private Clock clock;

    @Autowired
    private LaudoGateway laudoGateway;

    @Autowired
    private MetricasLaudo metricasLaudo;

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private RegraClassificacaoGateway regraClassificacaoGateway;

    @Test
    void executarComReenvioSimultaneoTest() {
        var laudoGravado = buscar(laudoRepository, laudo -> laudo.getProtocolo().equals("LAB-2026-000001"));
        var totalLaudos = laudoRepository.count();
        var laudo = laudo(ResultadoExame.BI_RADS_5, laudoGravado.getDataResultado());

        var laudoRecebido = Assertions.assertDoesNotThrow(() -> salvarLaudoUseCase().executar(laudo, LAB_CENTRAL));
        Assertions.assertTrue(laudoRecebido.reenvio());
        Assertions.assertEquals(laudoGravado.getId(), laudoRecebido.laudoId());
        Assertions.assertEquals(totalLaudos, laudoRepository.count());
    }

    @Test
    void executarComEnvioSimultaneoDiferenteTest() {
        var laudoGravado = buscar(laudoRepository, laudo -> laudo.getProtocolo().equals("LAB-2026-000001"));
        var laudo = laudo(ResultadoExame.BI_RADS_4, laudoGravado.getDataResultado());

        var excecao = Assertions.assertThrows(LaudoJaRecebidoException.class, () -> salvarLaudoUseCase().executar(laudo, LAB_CENTRAL));
        Assertions.assertEquals("O protocolo LAB-2026-000001 do laboratório 0000002 já foi recebido com dados diferentes!", excecao.getMessage());
    }

    private SalvarLaudoUseCase salvarLaudoUseCase() {
        return new SalvarLaudoUseCase(clock, gatewayQueNaoVeOutroEnvio(), metricasLaudo, regraClassificacaoGateway);
    }

    private LaudoGateway gatewayQueNaoVeOutroEnvio() {
        return new LaudoGateway() {

            private boolean primeiraBusca = true;

            @Override
            public Optional<Laudo> findByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo) {
                if (primeiraBusca) {
                    primeiraBusca = false;
                    return Optional.empty();
                }

                return laudoGateway.findByLaboratorioCnesAndProtocolo(laboratorioCnes, protocolo);
            }

            @Override
            public Optional<Laudo> findById(UUID id) {
                return laudoGateway.findById(id);
            }

            @Override
            public PaginaDTO<Laudo> listar(FiltroLaudos filtro, int pagina, int tamanho) {
                return laudoGateway.listar(filtro, pagina, tamanho);
            }

            @Override
            public Laudo save(Laudo laudo) {
                return laudoGateway.save(laudo);
            }
        };
    }

    private Laudo laudo(ResultadoExame resultado, LocalDate dataResultado) {
        return Laudo.receber(
                "LAB-2026-000001",
                "0000002",
                new Paciente("700000000000001", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                resultado,
                dataResultado);
    }
}