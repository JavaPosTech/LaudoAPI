package br.com.fiap.zelo.laudos.infra.adapter.database.entity.outbox;

import br.com.fiap.zelo.laudos.core.enums.SituacaoEvento;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evento_outbox", schema = "laudos")
public class EventoOutboxEntity {

    @Id
    private UUID id;

    @Column(name = "id_laudo", nullable = false)
    private UUID laudoId;

    @Column(nullable = false, length = 100)
    private String topico;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false, length = 100)
    private String chave;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoEvento situacao;

    @Column(nullable = false)
    private Integer tentativas;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_publicacao")
    private LocalDateTime dataPublicacao;
}