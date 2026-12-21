package br.com.fiap.laudoapi.core.domain.regra;

import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import lombok.Getter;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

@Getter
public class NovaVersaoRegras {

    private final int versao;
    private final int alteradas;
    private final LocalDate vigenteDesde;
    private final List<RegraClassificacao> regras;

    public NovaVersaoRegras(List<RegraClassificacao> regrasVigentes, List<AlteracaoRegraDTO> alteracoes, int versao, LocalDate vigenteDesde) {
        validarAlteracoes(alteracoes);

        var regrasPorCombinacao = new LinkedHashMap<String, RegraClassificacao>();

        regrasVigentes.forEach(regra -> regrasPorCombinacao.put(combinacao(regra.getTipoExame(), regra.getResultado()), copiar(regra, versao, vigenteDesde)));

        alteracoes.forEach(alteracao -> regrasPorCombinacao.put(combinacao(alteracao.tipoExame(), alteracao.resultado()), new RegraClassificacao(
                null,
                versao,
                alteracao.tipoExame(),
                alteracao.resultado(),
                alteracao.classificacao(),
                alteracao.conduta(),
                alteracao.prazoMetaDias(),
                vigenteDesde,
                null)));

        this.versao = versao;
        this.alteradas = alteracoes.size();
        this.vigenteDesde = vigenteDesde;
        this.regras = regrasPorCombinacao.values()
                .stream()
                .sorted(Comparator.comparing(RegraClassificacao::getTipoExame).thenComparing(RegraClassificacao::getResultado))
                .toList();
    }

    private void validarAlteracoes(List<AlteracaoRegraDTO> alteracoes) {
        if (alteracoes == null || alteracoes.isEmpty()) {
            throw new IllegalArgumentException("A nova versão precisa de ao menos uma alteração!");
        }

        var combinacoes = new HashSet<String>();

        alteracoes.forEach(alteracao -> {
            if (alteracao.tipoExame() == null || alteracao.resultado() == null) {
                throw new IllegalArgumentException("Cada alteração precisa do tipo de exame e do resultado!");
            }

            if (!alteracao.resultado().compativelCom(alteracao.tipoExame())) {
                throw new IllegalArgumentException("O resultado " + alteracao.resultado() + " não é válido para o exame " + alteracao.tipoExame() + "!");
            }

            if (!combinacoes.add(combinacao(alteracao.tipoExame(), alteracao.resultado()))) {
                throw new IllegalArgumentException("A combinação " + alteracao.tipoExame() + " com " + alteracao.resultado() + " aparece mais de uma vez nas alterações!");
            }
        });
    }

    private RegraClassificacao copiar(RegraClassificacao regra, int versao, LocalDate vigenteDesde) {
        return new RegraClassificacao(
                null,
                versao,
                regra.getTipoExame(),
                regra.getResultado(),
                regra.getClassificacao(),
                regra.getConduta(),
                regra.getPrazoMetaDias(),
                vigenteDesde,
                null);
    }

    private String combinacao(TipoExame tipoExame, ResultadoExame resultado) {
        return tipoExame + "/" + resultado;
    }
}