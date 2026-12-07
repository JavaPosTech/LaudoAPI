package br.com.fiap.zelo.laudos.infra.controller.dto.laudo;

import br.com.fiap.zelo.laudos.core.enums.ResultadoExame;
import br.com.fiap.zelo.laudos.core.enums.TipoExame;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record LaudoRequest(

        @Schema(example = "LAB-2026-000123")
        @NotBlank(message = "O protocolo do laudo é obrigatório!")
        @Size(max = 60, message = "O protocolo do laudo deve ter no máximo 60 caracteres!")
        String protocolo,

        @Schema(example = "0000002")
        @NotBlank(message = "O CNES do laboratório é obrigatório!")
        @Pattern(regexp = "\\d{7}", message = "O CNES do laboratório deve ter 7 dígitos!")
        String laboratorioCnes,

        @Valid
        @NotNull(message = "Os dados do paciente são obrigatórios!")
        PacienteRequest paciente,

        @Schema(example = "MAMOGRAFIA_RASTREAMENTO")
        @NotNull(message = "O tipo de exame é obrigatório!")
        TipoExame tipoExame,

        @Schema(example = "BI_RADS_5")
        @NotNull(message = "O resultado do exame é obrigatório!")
        ResultadoExame resultado,

        @Schema(example = "2026-12-01")
        @NotNull(message = "A data do resultado é obrigatória!")
        @PastOrPresent(message = "A data do resultado não pode estar no futuro!")
        LocalDate dataResultado

) {}