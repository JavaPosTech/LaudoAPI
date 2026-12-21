package br.com.fiap.laudoapi.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

@Transactional
@ActiveProfiles("test")
@Import(value = TestDataBaseConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@EmbeddedKafka(partitions = 1, topics = {"achados.classificados"})
public abstract class AbstractTest {

    @Autowired
    protected EmbeddedKafkaBroker embeddedKafkaBroker;

    protected <T> T buscar(JpaRepository<T, UUID> repository, Predicate<T> filtro) {
        return repository.findAll()
                .stream()
                .filter(filtro)
                .findFirst()
                .orElseThrow();
    }

    protected List<ConsumerRecord<String, String>> mensagens(String topico, String chave) {
        var propriedades = Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "teste-" + UUID.randomUUID(),
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        try (var consumidor = new DefaultKafkaConsumerFactory<>(propriedades, new StringDeserializer(), new StringDeserializer()).createConsumer()) {
            var particoes = consumidor.partitionsFor(topico, Duration.ofSeconds(10))
                    .stream()
                    .map(particao -> new TopicPartition(topico, particao.partition()))
                    .toList();

            consumidor.assign(particoes);
            consumidor.seekToBeginning(particoes);

            var fim = consumidor.endOffsets(particoes);
            var encontradas = new ArrayList<ConsumerRecord<String, String>>();

            while (particoes.stream().anyMatch(particao -> consumidor.position(particao) < fim.get(particao))) {
                consumidor.poll(Duration.ofMillis(500)).forEach(mensagem -> {
                    if (chave.equals(mensagem.key())) {
                        encontradas.add(mensagem);
                    }
                });
            }

            return encontradas;
        }
    }
}