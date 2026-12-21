package br.com.fiap.laudoapi.usecase.regra;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.usecase.regra.listar.ListarRegrasUseCase;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
class ListarRegrasUseCaseTest extends AbstractTest {

    @Autowired
    private ListarRegrasUseCase listarRegrasUseCase;

    @Test
    void executarTest() {
        var regras = Assertions.assertDoesNotThrow(() -> listarRegrasUseCase.executar(LocalDate.now()));

        Assertions.assertEquals(26, regras.size());
        Assertions.assertTrue(regras.stream().allMatch(regra -> regra.versao() == 1));
        Assertions.assertTrue(regras.stream().allMatch(regra -> regra.linhaCuidado() == regra.tipoExame().getLinhaCuidado()));
    }

    @Test
    void executarSemDataTest() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> listarRegrasUseCase.executar(null));
    }
}