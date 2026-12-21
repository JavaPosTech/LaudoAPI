package br.com.fiap.laudoapi.infra.controller.dto.laudo;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record FiltroLaudosRequest(

        @Parameter(description = "CNES da unidade de referência da paciente", example = "0000001")
        String unidade,

        @Parameter(description = "Código IBGE do município da paciente", example = "3550308")
        String municipio,

        @Parameter(description = "CNES do laboratório que enviou o laudo", example = "0000002")
        String laboratorio,

        @Parameter(description = "Situação do laudo", example = "CLASSIFICADO")
        SituacaoLaudo situacao,

        @Parameter(description = "Classificação do laudo", example = "CRITICO")
        Classificacao classificacao,

        @Parameter(description = "Início do período da data do resultado, incluído (yyyy-MM-dd)", example = "2026-12-01")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataInicio,

        @Parameter(description = "Fim do período da data do resultado, incluído (yyyy-MM-dd)", example = "2026-12-31")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataFim,

        @Parameter(description = "Página, a partir de 0", schema = @Schema(implementation = Integer.class, defaultValue = "0"))
        Integer page,

        @Parameter(description = "Tamanho da página, de 1 a 100", schema = @Schema(implementation = Integer.class, defaultValue = "20"))
        Integer size

) {
    public FiltroLaudosRequest {
        page = page != null ? page : 0;
        size = size != null ? size : 20;
    }
}