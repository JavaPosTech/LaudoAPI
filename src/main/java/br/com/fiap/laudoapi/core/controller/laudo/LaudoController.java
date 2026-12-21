package br.com.fiap.laudoapi.core.controller.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoDTO;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.core.usecase.laudo.buscar.BuscarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class LaudoController {

    private final BuscarLaudoUseCase buscarLaudoUseCase;
    private final SalvarLaudoUseCase salvarLaudoUseCase;

    public LaudoDTO buscarLaudo(UUID id) {
        return buscarLaudoUseCase.executar(id);
    }

    public LaudoRecebidoDTO salvarLaudo(Laudo laudo) {
        return salvarLaudoUseCase.executar(laudo);
    }
}