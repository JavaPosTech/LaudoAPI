package br.com.fiap.laudoapi.infra.metrica;

import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MetricaOutboxPendentes implements MeterBinder {

    private final EventoOutboxRepository eventoOutboxRepository;

    @Override
    public void bindTo(MeterRegistry meterRegistry) {
        Gauge.builder("zelo.outbox.pendentes", eventoOutboxRepository, repositorio -> repositorio.countBySituacao(SituacaoEvento.PENDENTE))
                .description("Eventos do outbox da LaudoAPI que ainda não foram publicados no Kafka")
                .register(meterRegistry);
    }
}