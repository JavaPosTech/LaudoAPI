package br.com.fiap.laudoapi.infra.handler.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.net.URI;
import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDTO(

        @Schema(example = "409")
        int status,

        @Schema(example = "Laudo Já Recebido!")
        String title,

        @Schema(example = "/v1/laudos")
        String instance,

        @Schema(example = "/LaudoAPI/problems/laudo-ja-recebido")
        URI type,

        @Schema(example = "O protocolo LAB-2026-000123 do laboratório 0000002 já foi recebido com dados diferentes!")
        String detail,

        Object errors,

        @Schema(example = "07/12/2026 - 17:30:00")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy - HH:mm:ss")
        LocalDateTime timestamp

) {
    public ErrorResponseDTO(int status, String title, String instance, String type, String detail, Object errors) {
        this(status, title, instance, URI.create(type), detail, errors, LocalDateTime.now());
    }

    public ErrorResponseDTO(int status, String title, String instance, String type, String detail) {
        this(status, title, instance, URI.create(type), detail, null, LocalDateTime.now());
    }
}