package br.com.fiap.laudoapi.infra.controller.dto.regra;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AlteracaoRegraRequest(

        @Schema(example = "MAMOGRAFIA_RASTREAMENTO")
        @NotNull(message = "O tipo de exame da alteração é obrigatório!")
        TipoExame tipoExame,

        @Schema(example = "BI_RADS_3")
        @NotNull(message = "O resultado da alteração é obrigatório!")
        ResultadoExame resultado,

        @Schema(example = "CRITICO")
        @NotNull(message = "A classificação da alteração é obrigatória!")
        Classificacao classificacao,

        @Schema(example = "Suspeita de câncer: solicitar biópsia.")
        @NotBlank(message = "A conduta da alteração é obrigatória!")
        @Size(max = 255, message = "A conduta deve ter no máximo 255 caracteres!")
        String conduta,

        @Schema(example = "7", nullable = true)
        @Positive(message = "O prazo da meta deve ser maior que zero!")
        Integer prazoMetaDias

) {}