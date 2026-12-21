package br.com.fiap.laudoapi.infra.config.bean.outbox;

import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.core.gateway.outbox.PublicadorEventos;
import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class OutboxBean {

    @Bean
    public PublicarEventosPendentesUseCase publicarEventosPendentesUseCase(Clock clock, PublicadorEventos publicadorEventos, EventoOutboxGateway eventoOutboxGateway) {
        return new PublicarEventosPendentesUseCase(clock, publicadorEventos, eventoOutboxGateway);
    }
}