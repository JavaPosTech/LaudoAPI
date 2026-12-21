package br.com.fiap.laudoapi.domain.acesso;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.domain.acesso.EscopoLaudo;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.enums.Papel;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.exceptions.AcessoNegadoException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class EscopoLaudoTest extends AbstractTest {

    @Test
    void validarEnvioTest() {
        var laudo = laudoDaMaria();
        var outroLaboratorio = new UsuarioAutenticado("lab.norte", Papel.LABORATORIO, "0000003", "3550308");

        Assertions.assertDoesNotThrow(() -> EscopoLaudo.validarEnvio(laudo, LAB_CENTRAL));
        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.validarEnvio(laudo, outroLaboratorio));
        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.validarEnvio(laudo, ANA_ENFERMEIRA));
    }

    @Test
    void validarConsultaTest() {
        var laudo = laudoDaMaria();

        Assertions.assertDoesNotThrow(() -> EscopoLaudo.validarConsulta(laudo, LAB_CENTRAL));
        Assertions.assertDoesNotThrow(() -> EscopoLaudo.validarConsulta(laudo, ANA_ENFERMEIRA));
        Assertions.assertDoesNotThrow(() -> EscopoLaudo.validarConsulta(laudo, CARLOS_NAVEGADOR));
        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.validarConsulta(laudo, BRUNO_ENFERMEIRO));
        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.validarConsulta(laudo, LUCIA_GESTORA));
    }

    @Test
    void restringirTest() {
        var filtro = new FiltroLaudos("0000009", "3304557", "0000003", null, null, null, null);

        Assertions.assertEquals("0000002", EscopoLaudo.restringir(filtro, LAB_CENTRAL).laboratorioCnes());
        Assertions.assertEquals("0000001", EscopoLaudo.restringir(filtro, ANA_ENFERMEIRA).unidadeReferenciaCnes());
        Assertions.assertEquals("3550308", EscopoLaudo.restringir(filtro, CARLOS_NAVEGADOR).municipioIbge());
        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.restringir(filtro, LUCIA_GESTORA));
    }

    @Test
    void restringirSemClaimTest() {
        var filtro = new FiltroLaudos(null, null, null, null, null, null, null);
        var ubsSemCnes = new UsuarioAutenticado("ubs.sem.cnes", Papel.PROFISSIONAL_UBS, null, "3550308");

        Assertions.assertThrows(AcessoNegadoException.class, () -> EscopoLaudo.restringir(filtro, ubsSemCnes));
    }

    private Laudo laudoDaMaria() {
        return Laudo.receber(
                "LAB-2026-000123",
                "0000002",
                new Paciente("700000000000003", "3550308", "0000001"),
                TipoExame.MAMOGRAFIA_RASTREAMENTO,
                ResultadoExame.BI_RADS_5,
                LocalDate.now());
    }
}