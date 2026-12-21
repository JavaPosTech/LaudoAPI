package br.com.fiap.laudoapi.infra.adapter.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.evento.AchadoClassificadoEvento;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsHash;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoSpecification;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import br.com.fiap.laudoapi.infra.adapter.mapper.outbox.EventoOutboxMapper;
import br.com.fiap.laudoapi.infra.config.TopicosKafkaProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LaudoJpaGateway implements LaudoGateway {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Order.desc("dataRecebimento"), Sort.Order.asc("id"));

    private final Clock clock;
    private final CnsHash cnsHash;
    private final JsonMapper jsonMapper;
    private final LaudoRepository laudoRepository;
    private final TopicosKafkaProperties topicosKafkaProperties;
    private final EventoOutboxRepository eventoOutboxRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<Laudo> findByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo) {
        return laudoRepository.findByLaboratorioCnesAndProtocolo(laboratorioCnes, protocolo).map(LaudoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Laudo> findById(UUID id) {
        return laudoRepository.findById(id).map(LaudoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaDTO<Laudo> listar(FiltroLaudos filtro, int pagina, int tamanho) {
        var resultado = laudoRepository.findAll(LaudoSpecification.porFiltro(filtro), PageRequest.of(pagina, tamanho, MAIS_RECENTES_PRIMEIRO));

        return new PaginaDTO<>(
                resultado.getContent().stream().map(LaudoMapper::toDomain).toList(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    @Override
    @Transactional
    public Laudo save(Laudo laudo) {
        var entity = LaudoMapper.toEntity(laudo, cnsHash.calcular(laudo.getPaciente().cns()));
        var laudoSalvo = laudoRepository.save(entity);

        laudo.eventosPendentes().forEach(this::gravarNoOutbox);
        laudo.limparEventos();

        return LaudoMapper.toDomain(laudoSalvo);
    }

    private void gravarNoOutbox(AchadoClassificadoEvento evento) {
        var payload = jsonMapper.writeValueAsString(evento);

        eventoOutboxRepository.save(EventoOutboxMapper.toEntity(evento, topicosKafkaProperties.achados(), payload, LocalDateTime.now(clock)));
    }
}