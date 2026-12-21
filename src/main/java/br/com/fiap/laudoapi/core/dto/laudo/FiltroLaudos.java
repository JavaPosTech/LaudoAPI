package br.com.fiap.laudoapi.core.dto.laudo;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;

import java.time.LocalDate;

public record FiltroLaudos(

        String unidadeReferenciaCnes,

        String municipioIbge,

        String laboratorioCnes,

        SituacaoLaudo situacao,

        Classificacao classificacao,

        LocalDate dataInicio,

        LocalDate dataFim

) {}