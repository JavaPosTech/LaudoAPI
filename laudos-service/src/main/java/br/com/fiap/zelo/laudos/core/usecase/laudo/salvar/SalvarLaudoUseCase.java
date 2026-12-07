package br.com.fiap.zelo.laudos.core.usecase.laudo.salvar;

import br.com.fiap.zelo.laudos.core.domain.laudo.Laudo;
import br.com.fiap.zelo.laudos.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.zelo.laudos.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.zelo.laudos.core.gateway.laudo.LaudoGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class SalvarLaudoUseCase {

    private final LaudoGateway laudoGateway;

    public LaudoRecebidoDTO executar(Laudo laudo) {
        if (laudoGateway.existsByLaboratorioCnesAndProtocolo(laudo.getLaboratorioCnes(), laudo.getProtocolo())) {
            log.warn("Laudo já recebido! Laboratório: {} | Protocolo: {}", laudo.getLaboratorioCnes(), laudo.getProtocolo());
            throw new LaudoJaRecebidoException("O laudo " + laudo.getProtocolo() + " do laboratório " + laudo.getLaboratorioCnes() + " já foi recebido!");
        }

        var laudoSalvo = laudoGateway.save(laudo);

        log.info("Laudo recebido! ID: {} | Exame: {} | Resultado: {}", laudoSalvo.getId(), laudoSalvo.getTipoExame(), laudoSalvo.getResultado());

        return new LaudoRecebidoDTO(laudoSalvo.getId(), laudoSalvo.getSituacao());
    }
}