package br.com.fiap.laudoapi.infra.adapter.gateway.outbox;

import br.com.fiap.laudoapi.core.domain.outbox.EventoOutbox;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import br.com.fiap.laudoapi.infra.adapter.mapper.outbox.EventoOutboxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventoOutboxJpaGateway implements EventoOutboxGateway {

    private final EventoOutboxRepository eventoOutboxRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EventoOutbox> buscarPendentes(int limite, LocalDateTime agora) {
        return eventoOutboxRepository.buscarPorSituacao(SituacaoEvento.PENDENTE, Limit.of(limite))
                .stream()
                .map(EventoOutboxMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void marcarPublicado(UUID id, LocalDateTime quando) {
        var evento = eventoOutboxRepository.findById(id).orElseThrow();

        evento.setSituacao(SituacaoEvento.PUBLICADO);
        evento.setDataPublicacao(quando);
    }

    @Override
    @Transactional
    public void registrarFalha(UUID id, String erro, LocalDateTime agora) {
        var evento = eventoOutboxRepository.findById(id).orElseThrow();

        evento.setTentativas(evento.getTentativas() + 1);
    }
}