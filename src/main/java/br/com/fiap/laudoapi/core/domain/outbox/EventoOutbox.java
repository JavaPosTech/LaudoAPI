package br.com.fiap.laudoapi.core.domain.outbox;

import java.util.UUID;

public record EventoOutbox(

        UUID id,

        String topico,

        String tipo,

        String chave,

        String payload,

        int tentativas

) {
    @Override
    public String toString() {
        return "EventoOutbox[id=" + id + ", topico=" + topico + ", tipo=" + tipo + ", chave=" + chave + ", tentativas=" + tentativas + "]";
    }
}