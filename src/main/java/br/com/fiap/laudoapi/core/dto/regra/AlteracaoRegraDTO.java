package br.com.fiap.laudoapi.core.dto.regra;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;

public record AlteracaoRegraDTO(

        TipoExame tipoExame,

        ResultadoExame resultado,

        Classificacao classificacao,

        String conduta,

        Integer prazoMetaDias

) {}