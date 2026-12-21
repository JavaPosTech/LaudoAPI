package br.com.fiap.laudoapi.core.gateway.regra;

import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegraClassificacaoGateway {

    List<RegraClassificacao> findVigentesEm(LocalDate data);

    Optional<RegraClassificacao> findVigente(TipoExame tipoExame, ResultadoExame resultado, LocalDate data);

    int buscarMaiorVersao();

    boolean existeVersaoFutura(LocalDate hoje);

    void criarVersao(List<RegraClassificacao> novas, int versaoAnterior, LocalDate fimAnterior);
}