package br.com.fiap.laudoapi.usecase.regra;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.exceptions.VersaoFuturaJaExisteException;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.regra.versionar.CriarVersaoRegrasUseCase;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.database.repository.regra.RegraClassificacaoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

@SpringBootTest
class CriarVersaoRegrasUseCaseTest extends AbstractTest {

    @Autowired
    private LaudoRepository laudoRepository;

    @Autowired
    private SalvarLaudoUseCase salvarLaudoUseCase;

    @Autowired
    private CriarVersaoRegrasUseCase criarVersaoRegrasUseCase;

    @Autowired
    private RegraClassificacaoRepository regraClassificacaoRepository;

    @Test
    void executarTest() {
        var amanha = LocalDate.now().plusDays(1);

        var versao = Assertions.assertDoesNotThrow(() -> criarVersaoRegrasUseCase.executar(amanha, List.of(biRads3Critico())));

        Assertions.assertEquals(2, versao.versao());
        Assertions.assertEquals(amanha, versao.vigenteDesde());
        Assertions.assertEquals(26, versao.totalRegras());
        Assertions.assertEquals(1, versao.alteradas());
        Assertions.assertEquals(52, regraClassificacaoRepository.count());
        Assertions.assertEquals(Classificacao.CRITICO, regraClassificacaoRepository.findVigente(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_3, amanha).orElseThrow().getClassificacao());
        Assertions.assertEquals(Classificacao.ATENCAO, regraClassificacaoRepository.findVigente(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_3, LocalDate.now()).orElseThrow().getClassificacao());
    }

    @Test
    void executarMantemClassificacaoDeHojeTest() {
        criarVersaoRegrasUseCase.executar(LocalDate.now().plusDays(1), List.of(biRads3Critico()));

        var laudo = Laudo.receber(
                "LAB-2026-008891",
                "0000002",
                new Paciente("700000000000004", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_3,
                LocalDate.now());

        var laudoRecebido = salvarLaudoUseCase.executar(laudo, LAB_CENTRAL);
        var regra = regraClassificacaoRepository.findById(laudoRepository.findById(laudoRecebido.laudoId()).orElseThrow().getRegraId()).orElseThrow();

        Assertions.assertEquals(Classificacao.ATENCAO, laudoRecebido.classificacao());
        Assertions.assertEquals(1, regra.getVersao());
    }

    @Test
    void executarComVersaoFuturaTest() {
        criarVersaoRegrasUseCase.executar(LocalDate.now().plusDays(1), List.of(biRads3Critico()));

        var depoisDeAmanha = LocalDate.now().plusDays(2);
        var alteracoes = List.of(biRads3Critico());

        Assertions.assertThrows(VersaoFuturaJaExisteException.class, () -> criarVersaoRegrasUseCase.executar(depoisDeAmanha, alteracoes));
    }

    @Test
    void executarNoPassadoTest() {
        var ontem = LocalDate.now().minusDays(1);
        var alteracoes = List.of(biRads3Critico());

        Assertions.assertThrows(IllegalArgumentException.class, () -> criarVersaoRegrasUseCase.executar(ontem, alteracoes));
    }

    private AlteracaoRegraDTO biRads3Critico() {
        return new AlteracaoRegraDTO(
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_3,
                Classificacao.CRITICO,
                "Suspeita de câncer: solicitar biópsia.",
                7);
    }
}