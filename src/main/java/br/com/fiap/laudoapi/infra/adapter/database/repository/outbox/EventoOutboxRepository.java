package br.com.fiap.laudoapi.infra.adapter.database.repository.outbox;

import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.entity.outbox.EventoOutboxEntity;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface EventoOutboxRepository extends JpaRepository<EventoOutboxEntity, UUID> {

    @Query("""
            select e from EventoOutboxEntity e
            where e.situacao = :situacao
              and (e.proximaTentativa is null or e.proximaTentativa <= :agora)
            order by e.dataCriacao, e.id
            """)
    List<EventoOutboxEntity> buscarProntosParaPublicar(@Param("situacao") SituacaoEvento situacao, @Param("agora") LocalDateTime agora, Limit limite);

    long countBySituacao(SituacaoEvento situacao);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update EventoOutboxEntity e
            set e.situacao = :pendente, e.tentativas = 0, e.proximaTentativa = null
            where e.situacao = :falha
            """)
    int reprocessar(@Param("falha") SituacaoEvento falha, @Param("pendente") SituacaoEvento pendente);
}