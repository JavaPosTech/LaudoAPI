package br.com.fiap.laudoapi.core.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;

import java.util.Optional;
import java.util.UUID;

public interface LaudoGateway {

    boolean existsByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);

    Optional<Laudo> findById(UUID id);

    Laudo save(Laudo laudo);
}