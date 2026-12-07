package br.com.fiap.zelo.laudos.infra.adapter.gateway.laudo;

import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;
import br.com.fiap.zelo.laudos.core.gateway.laudo.LaudoGateway;
import br.com.fiap.zelo.laudos.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.zelo.laudos.infra.adapter.mapper.laudo.LaudoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
    public Laudo save(Laudo laudo) {
        return LaudoMapper.toDomain(laudoRepository.save(LaudoMapper.toEntity(laudo)));
    }
}