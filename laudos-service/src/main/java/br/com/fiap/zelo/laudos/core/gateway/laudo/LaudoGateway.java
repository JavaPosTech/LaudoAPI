package br.com.fiap.zelo.laudos.core.gateway.laudo;

import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;

public interface LaudoGateway {

    boolean existsByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);

    Laudo save(Laudo laudo);
}