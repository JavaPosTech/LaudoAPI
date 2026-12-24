package br.com.fiap.laudoapi.core.usecase.laudo.salvar;

import br.com.fiap.laudoapi.core.domain.acesso.EscopoLaudo;
import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.dto.laudo.LaudoRecebidoDTO;
import br.com.fiap.laudoapi.core.exceptions.LaudoJaRecebidoException;
import br.com.fiap.laudoapi.core.exceptions.ProtocoloJaGravadoException;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.core.gateway.metrica.MetricasLaudo;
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
    private final MetricasLaudo metricasLaudo;
    private final RegraClassificacaoGateway regraClassificacaoGateway;

    public LaudoRecebidoDTO executar(Laudo laudo, UsuarioAutenticado usuario) {
        EscopoLaudo.validarEnvio(laudo, usuario);

        var laudoExistente = laudoGateway.findByLaboratorioCnesAndProtocolo(laudo.getLaboratorioCnes(), laudo.getProtocolo());

        if (laudoExistente.isPresent()) {
            return reenviar(laudoExistente.get(), laudo);
        }

        regraClassificacaoGateway.findVigente(laudo.getTipoExame(), laudo.getResultado(), laudo.getDataResultado())
                .ifPresentOrElse(
                        regra -> laudo.classificar(regra, LocalDateTime.now(clock)),
                        () -> log.warn("Laudo sem regra vigente! Protocolo: {} | Exame: {} | Resultado: {} | Data do resultado: {}", laudo.getProtocolo(), laudo.getTipoExame(), laudo.getResultado(), laudo.getDataResultado()));

        try {
            return gravar(laudo);
        } catch (ProtocoloJaGravadoException ex) {
            log.info("Reenvio simultâneo de laudo! Laboratório: {} | Protocolo: {}", laudo.getLaboratorioCnes(), laudo.getProtocolo());

            var laudoGravado = laudoGateway.findByLaboratorioCnesAndProtocolo(laudo.getLaboratorioCnes(), laudo.getProtocolo()).orElseThrow(() -> ex);

            return reenviar(laudoGravado, laudo);
        }
    }

    private LaudoRecebidoDTO gravar(Laudo laudo) {
        var laudoSalvo = laudoGateway.save(laudo);

        metricasLaudo.registrarRecebimento(laudoSalvo.getTipoExame(), laudoSalvo.getClassificacao());

        log.info("Laudo recebido! ID: {} | Exame: {} | Resultado: {} | Classificação: {}", laudoSalvo.getId(), laudoSalvo.getTipoExame(), laudoSalvo.getResultado(), laudoSalvo.getClassificacao());

        return LaudoRecebidoDTO.de(laudoSalvo, false);
    }

    private LaudoRecebidoDTO reenviar(Laudo laudoGravado, Laudo laudoRecebido) {
        if (!laudoGravado.mesmoConteudo(laudoRecebido)) {
            log.warn("Protocolo repetido com dados diferentes! Laboratório: {} | Protocolo: {} | Laudo gravado: {}", laudoRecebido.getLaboratorioCnes(), laudoRecebido.getProtocolo(), laudoGravado.getId());
            throw new LaudoJaRecebidoException("O protocolo " + laudoRecebido.getProtocolo() + " do laboratório " + laudoRecebido.getLaboratorioCnes() + " já foi recebido com dados diferentes!");
        }

        log.info("Reenvio de laudo já recebido! ID: {} | Laboratório: {} | Protocolo: {}", laudoGravado.getId(), laudoGravado.getLaboratorioCnes(), laudoGravado.getProtocolo());

        return LaudoRecebidoDTO.de(laudoGravado, true);
    }
}