package br.com.fiap.laudoapi.core.usecase.laudo.buscar;

import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.exceptions.LaudoNaoEncontradoException;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class BuscarLaudoUseCase {

    private final LaudoGateway laudoGateway;

    public LaudoDTO executar(UUID id) {
        return laudoGateway.findById(id)
                .map(LaudoDTO::de)
                .orElseThrow(() -> new LaudoNaoEncontradoException("Não existe laudo com o ID " + id + "!"));
    }
}