package br.com.fiap.laudoapi.infra.adapter.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsHash;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoSpecification;
import br.com.fiap.laudoapi.infra.adapter.mapper.laudo.LaudoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LaudoJpaGateway implements LaudoGateway {

    private static final Sort MAIS_RECENTES_PRIMEIRO = Sort.by(Sort.Order.desc("dataRecebimento"), Sort.Order.asc("id"));

    private final CnsHash cnsHash;
    private final LaudoRepository laudoRepository;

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

        return LaudoMapper.toDomain(laudoRepository.save(entity));
    }
}