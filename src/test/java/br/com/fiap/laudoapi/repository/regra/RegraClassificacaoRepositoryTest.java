package br.com.fiap.laudoapi.repository.regra;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.infra.adapter.database.repository.regra.RegraClassificacaoRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class RegraClassificacaoRepositoryTest extends AbstractTest {

    @Autowired
    private RegraClassificacaoRepository regraClassificacaoRepository;

    @Test
    void findVigentesEmTest() {
        var regras = Assertions.assertDoesNotThrow(() -> regraClassificacaoRepository.findVigentesEm(LocalDate.now()));

        Assertions.assertEquals(26, regras.size());
        Assertions.assertTrue(regraClassificacaoRepository.findVigentesEm(LocalDate.of(2025, 12, 31)).isEmpty());
    }

    @Test
    void findVigenteTest() {
        var regra = Assertions.assertDoesNotThrow(() -> regraClassificacaoRepository.findVigente(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.now()));

        Assertions.assertTrue(regra.isPresent());
        Assertions.assertEquals(Classificacao.CRITICO, regra.get().getClassificacao());
        Assertions.assertTrue(regraClassificacaoRepository.findVigente(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, LocalDate.of(2025, 12, 31)).isEmpty());
    }

    @Test
    void buscarMaiorVersaoTest() {
        var versao = Assertions.assertDoesNotThrow(() -> regraClassificacaoRepository.buscarMaiorVersao());
        Assertions.assertEquals(1, versao);
    }

    @Test
    void existsByVigenteDesdeAfterTest() {
        Assertions.assertFalse(regraClassificacaoRepository.existsByVigenteDesdeAfter(LocalDate.now()));
        Assertions.assertTrue(regraClassificacaoRepository.existsByVigenteDesdeAfter(LocalDate.of(2025, 12, 31)));
    }

    @Test
    void encerrarVersaoTest() {
        var encerradas = Assertions.assertDoesNotThrow(() -> regraClassificacaoRepository.encerrarVersao(1, LocalDate.now()));

        Assertions.assertEquals(26, encerradas);
        Assertions.assertTrue(regraClassificacaoRepository.findVigentesEm(LocalDate.now().plusDays(1)).isEmpty());
        Assertions.assertEquals(26, regraClassificacaoRepository.findVigentesEm(LocalDate.now()).size());
    }
}