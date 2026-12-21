package br.com.fiap.laudoapi.infra.adapter.mapper.outbox;

import br.com.fiap.laudoapi.core.domain.evento.AchadoClassificadoEvento;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;

import java.time.LocalDateTime;

public class EventoOutboxMapper {

    private EventoOutboxMapper() {}

    public static EventoOutboxEntity toEntity(AchadoClassificadoEvento evento, String topico, String payload, LocalDateTime dataCriacao) {
        var entity = new EventoOutboxEntity();

        entity.setId(evento.eventoId());
        entity.setLaudoId(evento.laudoId());
        entity.setTopico(topico);
        entity.setTipo(evento.tipo().name());
        entity.setChave(evento.laudoId().toString());
        entity.setPayload(payload);
        entity.setSituacao(SituacaoEvento.PENDENTE);
        entity.setTentativas(0);
        entity.setDataCriacao(dataCriacao);

        return entity;
    }
}