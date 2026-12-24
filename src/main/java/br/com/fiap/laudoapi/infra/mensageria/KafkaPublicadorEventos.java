package br.com.fiap.laudoapi.infra.mensageria;

import br.com.fiap.laudoapi.core.exceptions.PublicacaoEventoException;
import br.com.fiap.laudoapi.core.gateway.outbox.PublicadorEventos;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class KafkaPublicadorEventos implements PublicadorEventos {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public void publicar(String topico, String chave, String tipo, String payload) {
        var mensagem = new ProducerRecord<>(topico, chave, payload);
        mensagem.headers().add("tipo", tipo.getBytes(StandardCharsets.UTF_8));

        try {
            kafkaTemplate.send(mensagem).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new PublicacaoEventoException("A publicação no tópico " + topico + " foi interrompida!", ex);
        } catch (ExecutionException ex) {
            throw new PublicacaoEventoException("O Kafka recusou a mensagem do tópico " + topico + ": " + ex.getCause().getMessage() + "!", ex.getCause());
        } catch (TimeoutException ex) {
            throw new PublicacaoEventoException("O Kafka não confirmou a mensagem do tópico " + topico + " em 10 segundos!", ex);
        } catch (RuntimeException ex) {
            throw new PublicacaoEventoException("Não foi possível enviar a mensagem do tópico " + topico + ": " + ex.getMessage() + "!", ex);
        }
    }
}