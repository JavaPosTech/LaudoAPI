package br.com.fiap.zelo.laudos.core.domain.regra;

import br.com.fiap.zelo.laudos.core.enums.Classificacao;
import br.com.fiap.zelo.laudos.core.enums.ResultadoExame;
import br.com.fiap.zelo.laudos.core.enums.TipoExame;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
public class RegraClassificacao {

    private final UUID id;
    private final Integer versao;
    private final TipoExame tipoExame;
    private final ResultadoExame resultado;
    private final Classificacao classificacao;
    private final String conduta;
    private final Integer prazoMetaDias;
    private final LocalDate vigenteDesde;
    private final LocalDate vigenteAte;

    public RegraClassificacao(
            UUID id,
            Integer versao,
            TipoExame tipoExame,
            ResultadoExame resultado,
            Classificacao classificacao,
            String conduta,
            Integer prazoMetaDias,
            LocalDate vigenteDesde,
            LocalDate vigenteAte
    ) {
        validarVersao(versao);
        validarClassificacao(tipoExame, resultado, classificacao, conduta);
        validarVigencia(vigenteDesde, vigenteAte);

        this.id = id;
        this.versao = versao;
        this.tipoExame = tipoExame;
        this.resultado = resultado;
        this.classificacao = classificacao;
        this.conduta = conduta;
        this.prazoMetaDias = prazoMetaDias;
        this.vigenteDesde = vigenteDesde;
        this.vigenteAte = vigenteAte;
    }

    public boolean vigenteEm(LocalDate data) {
        return !data.isBefore(vigenteDesde) && (vigenteAte == null || !data.isAfter(vigenteAte));
    }

    private void validarVersao(Integer versao) {
        if (versao == null || versao <= 0) {
            throw new IllegalArgumentException("A versão da regra deve ser maior que zero!");
        }
    }

    private void validarClassificacao(TipoExame tipoExame, ResultadoExame resultado, Classificacao classificacao, String conduta) {
        if (tipoExame == null || resultado == null || classificacao == null) {
            throw new IllegalArgumentException("Tipo de exame, resultado e classificação da regra são obrigatórios!");
        }

        if (!resultado.compativelCom(tipoExame)) {
            throw new IllegalArgumentException("O resultado " + resultado + " não é válido para o exame " + tipoExame + "!");
        }

        if (conduta == null || conduta.isBlank()) {
            throw new IllegalArgumentException("A conduta da regra é obrigatória!");
        }
    }

    private void validarVigencia(LocalDate vigenteDesde, LocalDate vigenteAte) {
        if (vigenteDesde == null) {
            throw new IllegalArgumentException("O início da vigência da regra é obrigatório!");
        }

        if (vigenteAte != null && vigenteAte.isBefore(vigenteDesde)) {
            throw new IllegalArgumentException("O fim da vigência não pode ser anterior ao início!");
        }
    }
}