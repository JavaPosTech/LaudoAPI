package br.com.fiap.laudoapi.domain.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.evento.TipoEventoAchado;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@SpringBootTest
class LaudoTest extends AbstractTest {

    @Test
    void receberTest() {
        var laudo = Assertions.assertDoesNotThrow(() -> Laudo.receber(
                " LAB-2026-000123 ",
                "0000002",
                new Paciente("700000000000003", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now()));

        Assertions.assertNotNull(laudo.getId());
        Assertions.assertEquals("LAB-2026-000123", laudo.getProtocolo());
        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudo.getSituacao());
        Assertions.assertNull(laudo.getClassificacao());
    }

    @Test
    void receberComResultadoIncompativelTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        var excecao = Assertions.assertThrows(IllegalArgumentException.class, () -> Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                paciente,
                TipoExame.DNA_HPV,
                ResultadoExame.BI_RADS_5,
                LocalDate.now()));

        Assertions.assertEquals("O resultado BI_RADS_5 não é válido para o exame DNA_HPV!", excecao.getMessage());
    }

    @Test
    void receberComDataFuturaTest() {
        var paciente = new Paciente("700000000000003", "3550308", "0000001");

        var excecao = Assertions.assertThrows(IllegalArgumentException.class, () -> Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                paciente,
                TipoExame.CITOPATOLOGICO,
                ResultadoExame.CITOLOGIA_LSIL,
                LocalDate.now().plusDays(1)));

        Assertions.assertEquals("A data do resultado não pode estar no futuro!", excecao.getMessage());
    }

    @Test
    void mesmoConteudoTest() {
        var laudo = laudoBiRads5();
        var mesmoLaudo = laudoBiRads5();
        var outroResultado = Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                new Paciente("700000000000003", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_4,
                LocalDate.now());
        var outraPaciente = Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                new Paciente("700000000000009", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now());

        Assertions.assertTrue(laudo.mesmoConteudo(mesmoLaudo));
        Assertions.assertFalse(laudo.mesmoConteudo(outroResultado));
        Assertions.assertFalse(laudo.mesmoConteudo(outraPaciente));
    }

    @Test
    void classificarTest() {
        var agora = LocalDateTime.now();
        var laudo = laudoBiRads5();
        var regra = regraBiRads5(ResultadoExame.BI_RADS_5, LocalDate.now().minusYears(1));

        Assertions.assertDoesNotThrow(() -> laudo.classificar(regra, agora));

        Assertions.assertEquals(SituacaoLaudo.CLASSIFICADO, laudo.getSituacao());
        Assertions.assertEquals(Classificacao.CRITICO, laudo.getClassificacao());
        Assertions.assertEquals("Suspeita de câncer: solicitar biópsia.", laudo.getConduta());
        Assertions.assertEquals(regra.getId(), laudo.getRegraId());
        Assertions.assertEquals(agora, laudo.getDataClassificacao());
    }

    @Test
    void classificarRegistraEventoTest() {
        var agora = LocalDateTime.of(2026, 11, 2, 10, 30, 15, 123_000_000);
        var laudo = laudoBiRads5();
        var regra = regraBiRads5(ResultadoExame.BI_RADS_5, LocalDate.now().minusYears(1));

        laudo.classificar(regra, agora);

        var eventos = laudo.eventosPendentes();

        Assertions.assertEquals(1, eventos.size());
        Assertions.assertEquals(TipoEventoAchado.AchadoCritico, eventos.getFirst().tipo());
        Assertions.assertEquals(1, eventos.getFirst().versao());
        Assertions.assertEquals(OffsetDateTime.of(2026, 11, 2, 10, 30, 15, 0, ZoneOffset.ofHours(-3)), eventos.getFirst().ocorridoEm());
        Assertions.assertEquals(laudo.getId(), eventos.getFirst().laudoId());
        Assertions.assertEquals(7, eventos.getFirst().prazoMetaDias());
        Assertions.assertFalse(eventos.getFirst().toString().contains("700000000000003"));

        laudo.limparEventos();

        Assertions.assertTrue(laudo.eventosPendentes().isEmpty());
    }

    @Test
    void classificarRotinaNaoRegistraEventoTest() {
        var laudo = laudoBiRads5();
        var regra = new RegraClassificacao(UUID.randomUUID(), 1, TipoExame.MAMOGRAFIA_RASTREAMENTO, ResultadoExame.BI_RADS_5, Classificacao.ROTINA, "Seguir o rastreamento de rotina.", null, LocalDate.now().minusYears(1), null);

        laudo.classificar(regra, LocalDateTime.now());

        Assertions.assertTrue(laudo.eventosPendentes().isEmpty());
    }

    @Test
    void classificarDuasVezesTest() {
        var laudo = laudoBiRads5();
        var regra = regraBiRads5(ResultadoExame.BI_RADS_5, LocalDate.now().minusYears(1));

        laudo.classificar(regra, LocalDateTime.now());

        Assertions.assertThrows(IllegalArgumentException.class, () -> laudo.classificar(regra, LocalDateTime.now()));
    }

    @Test
    void classificarComRegraDeOutroResultadoTest() {
        var laudo = laudoBiRads5();
        var regra = regraBiRads5(ResultadoExame.BI_RADS_4, LocalDate.now().minusYears(1));

        Assertions.assertThrows(IllegalArgumentException.class, () -> laudo.classificar(regra, LocalDateTime.now()));
        Assertions.assertEquals(SituacaoLaudo.RECEBIDO, laudo.getSituacao());
    }

    @Test
    void classificarComRegraForaDaVigenciaTest() {
        var laudo = laudoBiRads5();
        var regra = regraBiRads5(ResultadoExame.BI_RADS_5, LocalDate.now().plusDays(1));

        Assertions.assertThrows(IllegalArgumentException.class, () -> laudo.classificar(regra, LocalDateTime.now()));
        Assertions.assertNull(laudo.getClassificacao());
    }

    private Laudo laudoBiRads5() {
        return Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                new Paciente("700000000000003", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now());
    }

    private RegraClassificacao regraBiRads5(ResultadoExame resultado, LocalDate vigenteDesde) {
        return new RegraClassificacao(
                UUID.randomUUID(),
                1,
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                resultado,
                Classificacao.CRITICO,
                "Suspeita de câncer: solicitar biópsia.",
                7,
                vigenteDesde,
                null);
    }
}