package br.com.fiap.laudoapi.core.usecase.outbox.publicar;

import br.com.fiap.laudoapi.core.domain.outbox.EventoOutbox;
import br.com.fiap.laudoapi.core.dto.outbox.PublicacaoOutboxDTO;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.core.gateway.outbox.PublicadorEventos;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
public class PublicarEventosPendentesUseCase {

    private final Clock clock;
    private final PublicadorEventos publicadorEventos;
    private final EventoOutboxGateway eventoOutboxGateway;

    public PublicacaoOutboxDTO executar() {
        var pendentes = eventoOutboxGateway.buscarPendentes(50, LocalDateTime.now(clock));
        var publicados = 0;

        for (var evento : pendentes) {
            if (publicar(evento)) {
                publicados++;
            }
        }

        if (!pendentes.isEmpty()) {
            log.info("Outbox processado! Publicados: {} | Falhas: {}", publicados, pendentes.size() - publicados);
        }

        return new PublicacaoOutboxDTO(publicados, pendentes.size() - publicados);
    }

    private boolean publicar(EventoOutbox evento) {
        try {
            publicadorEventos.publicar(evento.topico(), evento.chave(), evento.tipo(), evento.payload());
            eventoOutboxGateway.marcarPublicado(evento.id(), LocalDateTime.now(clock));

            return true;
        } catch (RuntimeException ex) {
            log.warn("Falha ao publicar evento! Evento: {} | Tipo: {} | Tentativa: {} | Erro: {}", evento.id(), evento.tipo(), evento.tentativas() + 1, ex.getMessage());
            eventoOutboxGateway.registrarFalha(evento.id(), ex.getMessage(), LocalDateTime.now(clock));

            return false;
        }
    }
}