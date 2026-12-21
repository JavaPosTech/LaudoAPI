package br.com.fiap.laudoapi.infra.controller.dto.regra;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record NovaVersaoRegrasRequest(

        @Schema(example = "2027-01-01", description = "Data em que a nova versão entra em vigor. A versão anterior termina no dia anterior.")
        @NotNull(message = "A data de início da nova versão é obrigatória!")
        LocalDate vigenteDesde,

        @Valid
        @NotEmpty(message = "A nova versão precisa de ao menos uma alteração!")
        List<AlteracaoRegraRequest> alteracoes

) {}