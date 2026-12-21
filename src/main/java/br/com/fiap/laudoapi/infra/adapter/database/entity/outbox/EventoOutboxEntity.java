package br.com.fiap.laudoapi.infra.adapter.database.entity.outbox;

import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.infra.adapter.database.converter.PayloadCriptografadoConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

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

    @Convert(converter = PayloadCriptografadoConverter.class)
    @Column(nullable = false, columnDefinition = "text")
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

    @Column(name = "proxima_tentativa")
    private LocalDateTime proximaTentativa;

    @Column(name = "ultimo_erro", length = 500)
    private String ultimoErro;
}