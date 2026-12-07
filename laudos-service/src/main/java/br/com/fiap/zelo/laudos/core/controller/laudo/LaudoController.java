package br.com.fiap.zelo.laudos.core.controller.laudo;

import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;
import br.com.fiap.zelo.laudos.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.zelo.laudos.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class LaudoController {

    private final SalvarLaudoUseCase salvarLaudoUseCase;

    public LaudoRecebidoDTO salvarLaudo(Laudo laudo) {
        return salvarLaudoUseCase.executar(laudo);
    }
}