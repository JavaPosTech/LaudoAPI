package br.com.fiap.laudoapi.core.gateway.outbox;

import br.com.fiap.laudoapi.core.domain.outbox.EventoOutbox;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventoOutboxGateway {

    List<EventoOutbox> buscarPendentes(int limite, LocalDateTime agora);

    void marcarPublicado(UUID id, LocalDateTime quando);

    void registrarFalha(UUID id, String erro, LocalDateTime agora);

    int reprocessarFalhas();
}