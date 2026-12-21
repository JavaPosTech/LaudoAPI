package br.com.fiap.laudoapi.core.dto.regra;

import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.LinhaCuidado;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;

import java.time.LocalDate;
import java.util.UUID;

public record RegraDTO(

        UUID id,

        Integer versao,

        LinhaCuidado linhaCuidado,

        TipoExame tipoExame,

        ResultadoExame resultado,

        Classificacao classificacao,

        String conduta,

        Integer prazoMetaDias,

        LocalDate vigenteDesde,

        LocalDate vigenteAte

) {
    public static RegraDTO de(RegraClassificacao regra) {
        return new RegraDTO(
                regra.getId(),
                regra.getVersao(),
                regra.getTipoExame().getLinhaCuidado(),
                regra.getTipoExame(),
                regra.getResultado(),
                regra.getClassificacao(),
                regra.getConduta(),
                regra.getPrazoMetaDias(),
                regra.getVigenteDesde(),
                regra.getVigenteAte()
        );
    }
}