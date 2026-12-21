package br.com.fiap.laudoapi.core.gateway.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.PaginaDTO;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;

import java.util.Optional;
import java.util.UUID;

public interface LaudoGateway {

    Optional<Laudo> findByLaboratorioCnesAndProtocolo(String laboratorioCnes, String protocolo);

    Optional<Laudo> findById(UUID id);

    PaginaDTO<Laudo> listar(FiltroLaudos filtro, int pagina, int tamanho);

    Laudo save(Laudo laudo);
}