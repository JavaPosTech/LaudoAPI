package br.com.fiap.laudoapi.infra.adapter.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LaudoJpaGateway implements LaudoGateway {

    private final LaudoRepository laudoRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean existsByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo) {
        return laudoRepository.existsByLaboratorioCnesAndProtocolo(laboratorioCnes, protocolo);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Laudo> findById(UUID id) {
        return laudoRepository.findById(id).map(LaudoMapper::toDomain);
    }

    @Override
    @Transactional
    public Laudo save(Laudo laudo) {
        return LaudoMapper.toDomain(laudoRepository.save(LaudoMapper.toEntity(laudo)));
    }
}