package br.com.fiap.zelo.laudos.infra.controller.dto.laudo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PacienteRequest(

        @Schema(example = "700000000000003")
        @NotBlank(message = "O CNS do paciente é obrigatório!")
        @Pattern(regexp = "\\d{15}", message = "O CNS do paciente deve ter 15 dígitos!")
        String cns,

        @Schema(example = "3550308")
        @NotBlank(message = "O município do paciente é obrigatório!")
        @Pattern(regexp = "\\d{7}", message = "O código IBGE do município deve ter 7 dígitos!")
        String municipioIbge,

        @Schema(example = "0000001")
        @NotBlank(message = "A unidade de referência do paciente é obrigatória!")
        @Pattern(regexp = "\\d{7}", message = "O CNES da unidade de referência deve ter 7 dígitos!")
        String unidadeReferenciaCnes

) {}