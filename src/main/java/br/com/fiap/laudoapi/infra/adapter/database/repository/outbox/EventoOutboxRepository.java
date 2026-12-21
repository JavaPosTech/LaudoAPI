package br.com.fiap.laudoapi.infra.adapter.database.repository.outbox;

import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventoOutboxRepository extends JpaRepository<EventoOutboxEntity, UUID> {

    @Query("select e from EventoOutboxEntity e where e.situacao = :situacao order by e.dataCriacao, e.id")
    List<EventoOutboxEntity> buscarPorSituacao(@Param("situacao") SituacaoEvento situacao, Limit limite);
}