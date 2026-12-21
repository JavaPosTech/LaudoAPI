package br.com.fiap.laudoapi.core.dto.outbox;

public record PublicacaoOutboxDTO(

        int publicados,

        int falhas

) {}