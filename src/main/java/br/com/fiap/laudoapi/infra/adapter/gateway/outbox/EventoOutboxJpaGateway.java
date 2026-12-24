package br.com.fiap.laudoapi.infra.adapter.gateway.outbox;

import br.com.fiap.laudoapi.core.domain.outbox.EventoOutbox;
import br.com.fiap.laudoapi.core.domain.outbox.PoliticaNovaTentativa;
import br.com.fiap.laudoapi.core.enums.SituacaoEvento;
import br.com.fiap.laudoapi.core.gateway.outbox.EventoOutboxGateway;
import br.com.fiap.laudoapi.infra.adapter.database.repository.outbox.EventoOutboxRepository;
import br.com.fiap.laudoapi.infra.adapter.mapper.outbox.EventoOutboxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EventoOutboxJpaGateway implements EventoOutboxGateway {

    private final JsonMapper jsonMapper;
    private final EventoOutboxRepository eventoOutboxRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EventoOutbox> buscarPendentes(int limite, LocalDateTime agora) {
        return eventoOutboxRepository.buscarProntosParaPublicar(SituacaoEvento.PENDENTE, agora, Limit.of(limite))
                .stream()
                .map(EventoOutboxMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void marcarPublicado(UUID id, LocalDateTime quando) {
        var evento = eventoOutboxRepository.findById(id).orElseThrow();

        evento.setSituacao(SituacaoEvento.PUBLICADO);
        evento.setDataPublicacao(quando);
        evento.setProximaTentativa(null);
        evento.setPayload(mascararCns(evento.getPayload()));
    }

    @Override
    @Transactional
    public void registrarFalha(UUID id, String erro, LocalDateTime agora) {
        var evento = eventoOutboxRepository.findById(id).orElseThrow();
        var tentativas = evento.getTentativas() + 1;

        evento.setTentativas(tentativas);
        evento.setUltimoErro(PoliticaNovaTentativa.resumirErro(erro));

        if (PoliticaNovaTentativa.esgotou(tentativas)) {
            evento.setSituacao(SituacaoEvento.FALHA);
            evento.setProximaTentativa(null);
        } else {
            evento.setProximaTentativa(PoliticaNovaTentativa.proximaTentativa(tentativas, agora));
        }
    }

    @Override
    @Transactional
    public int reprocessarFalhas() {
        return eventoOutboxRepository.reprocessar(SituacaoEvento.FALHA, SituacaoEvento.PENDENTE);
    }

    private String mascararCns(String payload) {
        var evento = jsonMapper.readTree(payload);

        if (evento.get("paciente") instanceof ObjectNode paciente && paciente.hasNonNull("cns")) {
            var cns = paciente.get("cns").asString();

            paciente.put("cns", "***" + cns.substring(Math.max(0, cns.length() - 4)));
        }

        return jsonMapper.writeValueAsString(evento);
    }
}