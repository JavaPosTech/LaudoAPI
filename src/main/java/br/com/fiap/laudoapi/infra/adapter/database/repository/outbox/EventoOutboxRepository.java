package br.com.fiap.laudoapi.infra.adapter.database.repository.outbox;

import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EventoOutboxRepository extends JpaRepository<EventoOutboxEntity, UUID> {

}