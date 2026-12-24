package br.com.fiap.laudoapi.core.usecase.outbox.reprocessar;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.outbox.ReprocessamentoOutboxDTO;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class ReprocessarEventosFalhaUseCase {

    private final EventoOutboxGateway eventoOutboxGateway;

    public ReprocessamentoOutboxDTO executar(UsuarioAutenticado usuario) {
        var reprocessados = eventoOutboxGateway.reprocessarFalhas();

        log.info("Eventos em FALHA devolvidos para PENDENTE! Quantidade: {} | Usuário: {}", reprocessados, usuario.login());

        return new ReprocessamentoOutboxDTO(reprocessados);
    }
}