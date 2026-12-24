package br.com.fiap.laudoapi.core.usecase.regra.versionar;

import br.com.fiap.laudoapi.core.domain.regra.NovaVersaoRegras;
import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.core.dto.regra.VersaoRegrasDTO;
import br.com.fiap.laudoapi.core.exceptions.VersaoFuturaJaExisteException;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class CriarVersaoRegrasUseCase {

    private final Clock clock;
    private final RegraClassificacaoGateway regraClassificacaoGateway;

    public VersaoRegrasDTO executar(LocalDate vigenteDesde, List<AlteracaoRegraDTO> alteracoes) {
        var hoje = LocalDate.now(clock);

        validarInicio(vigenteDesde, hoje);

        if (regraClassificacaoGateway.existeVersaoFutura(hoje)) {
            throw new VersaoFuturaJaExisteException("Já existe uma versão da tabela de regras que ainda não entrou em vigor!");
        }

        var regrasVigentes = regraClassificacaoGateway.findVigentesEm(hoje);

        var inicioVersaoVigente = regrasVigentes.stream()
                .map(RegraClassificacao::getVigenteDesde)
                .max(LocalDate::compareTo);

        if (inicioVersaoVigente.isPresent() && !vigenteDesde.isAfter(inicioVersaoVigente.get())) {
            throw new IllegalArgumentException("A nova versão tem de começar depois de " + inicioVersaoVigente.get() + ", início da versão vigente!");
        }

        var versaoAnterior = regraClassificacaoGateway.buscarMaiorVersao();
        var novaVersao = new NovaVersaoRegras(regrasVigentes, alteracoes, versaoAnterior + 1, vigenteDesde);

        regraClassificacaoGateway.criarVersao(novaVersao.getRegras(), versaoAnterior, vigenteDesde.minusDays(1));

        log.info("Nova versão da tabela de regras! Versão: {} | Vigente desde: {} | Regras: {} | Alteradas: {}", novaVersao.getVersao(), vigenteDesde, novaVersao.getRegras().size(), novaVersao.getAlteradas());

        return new VersaoRegrasDTO(novaVersao.getVersao(), vigenteDesde, novaVersao.getRegras().size(), novaVersao.getAlteradas());
    }

    private void validarInicio(LocalDate vigenteDesde, LocalDate hoje) {
        if (vigenteDesde == null) {
            throw new IllegalArgumentException("A data de início da nova versão é obrigatória!");
        }

        if (vigenteDesde.isBefore(hoje)) {
            throw new IllegalArgumentException("A nova versão não pode começar no passado!");
        }
    }
}