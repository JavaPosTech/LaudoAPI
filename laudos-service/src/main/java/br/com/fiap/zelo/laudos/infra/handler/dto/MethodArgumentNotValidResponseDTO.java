package br.com.fiap.zelo.laudos.infra.handler.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record MethodArgumentNotValidResponseDTO(

        @Schema(example = "laboratorioCnes")
        String campo,

        @Schema(example = "O CNES do laboratório deve ter 7 dígitos!")
        String mensagem

) {}