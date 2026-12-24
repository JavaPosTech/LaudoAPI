package br.com.fiap.laudoapi.infra.config.bean.outbox;

import br.com.fiap.laudoapi.core.controller.outbox.OutboxController;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.core.gateway.outbox.PublicadorEventos;
import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import br.com.fiap.laudoapi.core.usecase.outbox.reprocessar.ReprocessarEventosFalhaUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class OutboxBean {

    @Bean
    public PublicarEventosPendentesUseCase publicarEventosPendentesUseCase(Clock clock, PublicadorEventos publicadorEventos, EventoOutboxGateway eventoOutboxGateway) {
        return new PublicarEventosPendentesUseCase(clock, publicadorEventos, eventoOutboxGateway);
    }

    @Bean
    public ReprocessarEventosFalhaUseCase reprocessarEventosFalhaUseCase(EventoOutboxGateway eventoOutboxGateway) {
        return new ReprocessarEventosFalhaUseCase(eventoOutboxGateway);
    }

    @Bean
    public OutboxController outboxController(ReprocessarEventosFalhaUseCase reprocessarEventosFalhaUseCase) {
        return new OutboxController(reprocessarEventosFalhaUseCase);
    }
}