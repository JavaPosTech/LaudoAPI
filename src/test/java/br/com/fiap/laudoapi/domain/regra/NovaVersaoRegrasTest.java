package br.com.fiap.laudoapi.domain.regra;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.regra.NovaVersaoRegras;
import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class NovaVersaoRegrasTest extends AbstractTest {

    @Test
    void novaVersaoRegrasTest() {
        var vigenteDesde = LocalDate.now().plusDays(1);
        var vigentes = List.of(
                regra(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_3, Classificacao.ATENCAO),
                regra(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, Classificacao.CRITICO));
        var alteracoes = List.of(
                new AlteracaoRegraDTO(TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_3, Classificacao.CRITICO, "Suspeita de câncer: solicitar biópsia.", 7),
                new AlteracaoRegraDTO(TipoExame.DNA_HPV, ResultadoExame.HPV_16_18_DETECTADO, Classificacao.CRITICO, "Encaminhar para colposcopia.", 7));

        var novaVersao = Assertions.assertDoesNotThrow(() -> new NovaVersaoRegras(vigentes, alteracoes, 2, vigenteDesde));

        Assertions.assertEquals(3, novaVersao.getRegras().size());
        Assertions.assertEquals(2, novaVersao.getAlteradas());
        Assertions.assertTrue(novaVersao.getRegras().stream().allMatch(regra -> regra.getVersao() == 2 && regra.getId() == null));
        Assertions.assertTrue(novaVersao.getRegras().stream().allMatch(regra -> regra.getVigenteDesde().equals(vigenteDesde) && regra.getVigenteAte() == null));
        Assertions.assertEquals(Classificacao.CRITICO, classificacaoDe(novaVersao, ResultadoExame.BI_RADS_3));
        Assertions.assertEquals(Classificacao.CRITICO, classificacaoDe(novaVersao, ResultadoExame.BI_RADS_5));
        Assertions.assertEquals(Classificacao.CRITICO, classificacaoDe(novaVersao, ResultadoExame.HPV_16_18_DETECTADO));
    }

    @Test
    void novaVersaoRegrasComCombinacaoRepetidaTest() {
        var vigenteDesde = LocalDate.now().plusDays(1);
        var vigentes = List.<RegraClassificacao>of();
        var alteracoes = List.of(
                new AlteracaoRegraDTO(TipoExame.DNA_HPV, ResultadoExame.HPV_16_18_DETECTADO, Classificacao.CRITICO, "Encaminhar para colposcopia.", 7),
                new AlteracaoRegraDTO(TipoExame.DNA_HPV, ResultadoExame.HPV_16_18_DETECTADO, Classificacao.ATENCAO, "Repetir.", 30));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new NovaVersaoRegras(vigentes, alteracoes, 2, vigenteDesde));
    }

    @Test
    void novaVersaoRegrasComParIncompativelTest() {
        var vigenteDesde = LocalDate.now().plusDays(1);
        var vigentes = List.<RegraClassificacao>of();
        var alteracoes = List.of(new AlteracaoRegraDTO(TipoExame.DNA_HPV, ResultadoExame.BI_RADS_5, Classificacao.CRITICO, "Suspeita de câncer: solicitar biópsia.", 7));

        Assertions.assertThrows(IllegalArgumentException.class, () -> new NovaVersaoRegras(vigentes, alteracoes, 2, vigenteDesde));
        Assertions.assertThrows(IllegalArgumentException.class, () -> new NovaVersaoRegras(vigentes, List.of(), 2, vigenteDesde));
    }

    private Classificacao classificacaoDe(NovaVersaoRegras novaVersao, ResultadoExame resultado) {
        return novaVersao.getRegras()
                .stream()
                .filter(regra -> regra.getResultado() == resultado)
                .findFirst()
                .orElseThrow()
                .getClassificacao();
    }

    private RegraClassificacao regra(TipoExame tipoExame, ResultadoExame resultado, Classificacao classificacao) {
        return new RegraClassificacao(UUID.randomUUID(), 1, tipoExame, resultado, classificacao, "Conduta da versão 1.", 30, LocalDate.of(2026, 1, 1), null);
    }
}