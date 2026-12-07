package br.com.fiap.laudoapi.core.controller.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LaudoController {

    private final SalvarLaudoUseCase salvarLaudoUseCase;

    public LaudoRecebidoDTO salvarLaudo(Laudo laudo) {
        return salvarLaudoUseCase.executar(laudo);
    }
}