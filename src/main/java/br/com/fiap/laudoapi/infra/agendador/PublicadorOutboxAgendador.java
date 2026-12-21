package br.com.fiap.laudoapi.infra.agendador;

import br.com.fiap.laudoapi.core.usecase.outbox.publicar.PublicarEventosPendentesUseCase;
import lombok.RequiredArgsConstructor;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnBooleanProperty(name = "zelo.agendamentos.ativos", matchIfMissing = true)
public class PublicadorOutboxAgendador {

    private final PublicarEventosPendentesUseCase publicarEventosPendentesUseCase;

    @Scheduled(fixedDelayString = "${zelo.outbox.intervalo:PT2S}")
    @SchedulerLock(name = "publicar-outbox-laudos", lockAtMostFor = "PT1M")
    public void publicarPendentes() {
        publicarEventosPendentesUseCase.executar();
    }
}