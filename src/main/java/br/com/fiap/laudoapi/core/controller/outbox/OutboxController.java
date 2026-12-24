package br.com.fiap.laudoapi.core.controller.outbox;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.outbox.ReprocessamentoOutboxDTO;
import br.com.fiap.laudoapi.core.usecase.outbox.reprocessar.ReprocessarEventosFalhaUseCase;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OutboxController {

    private final ReprocessarEventosFalhaUseCase reprocessarEventosFalhaUseCase;

    public ReprocessamentoOutboxDTO salvarReprocessamento(UsuarioAutenticado usuario) {
        return reprocessarEventosFalhaUseCase.executar(usuario);
    }
}