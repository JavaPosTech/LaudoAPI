package br.com.fiap.laudoapi.core.usecase.laudo.salvar;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;

@Slf4j
@RequiredArgsConstructor
public class SalvarLaudoUseCase {

    private final Clock clock;
    private final LaudoGateway laudoGateway;
    private final RegraClassificacaoGateway regraClassificacaoGateway;

    public LaudoRecebidoDTO executar(Laudo laudo) {
        if (laudoGateway.existsByLaboratorioCnesAndProtocolo(laudo.getLaboratorioCnes(), laudo.getProtocolo())) {
            log.warn("Laudo já recebido! Laboratório: {} | Protocolo: {}", laudo.getLaboratorioCnes(), laudo.getProtocolo());
            throw new LaudoJaRecebidoException("O laudo " + laudo.getProtocolo() + " do laboratório " + laudo.getLaboratorioCnes() + " já foi recebido!");
        }

        regraClassificacaoGateway.findVigente(laudo.getTipoExame(), laudo.getResultado(), laudo.getDataResultado())
                .ifPresentOrElse(
                        regra -> laudo.classificar(regra, LocalDateTime.now(clock)),
                        () -> log.warn("Laudo sem regra vigente! Protocolo: {} | Exame: {} | Resultado: {} | Data do resultado: {}", laudo.getProtocolo(), laudo.getTipoExame(), laudo.getResultado(), laudo.getDataResultado()));

        var laudoSalvo = laudoGateway.save(laudo);

        log.info("Laudo recebido! ID: {} | Exame: {} | Resultado: {} | Classificação: {}", laudoSalvo.getId(), laudoSalvo.getTipoExame(), laudoSalvo.getResultado(), laudoSalvo.getClassificacao());

        return new LaudoRecebidoDTO(laudoSalvo.getId(), laudoSalvo.getSituacao(), laudoSalvo.getClassificacao());
    }
}