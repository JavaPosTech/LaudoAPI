package br.com.fiap.laudoapi.core.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;

public interface LaudoGateway {

    boolean existsByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);

    Laudo save(Laudo laudo);
}