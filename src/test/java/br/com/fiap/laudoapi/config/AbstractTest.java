package br.com.fiap.laudoapi.config;

import br.com.fiap.laudoapi.core.dto.UsuarioAutenticado;
import br.com.fiap.laudoapi.core.enums.Papel;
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
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

@Transactional
@ActiveProfiles("test")
@Import(value = TestDataBaseConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@EmbeddedKafka(partitions = 1, topics = {"achados.classificados"})
public abstract class AbstractTest {

    protected static final UsuarioAutenticado LAB_CENTRAL = new UsuarioAutenticado("lab.central", Papel.LABORATORIO, "0000002", "3550308");
    protected static final UsuarioAutenticado ANA_ENFERMEIRA = new UsuarioAutenticado("ana.enfermeira", Papel.PROFISSIONAL_UBS, "0000001", "3550308");
    protected static final UsuarioAutenticado BRUNO_ENFERMEIRO = new UsuarioAutenticado("bruno.enfermeiro", Papel.PROFISSIONAL_UBS, "0000009", "3550308");
    protected static final UsuarioAutenticado CARLOS_NAVEGADOR = new UsuarioAutenticado("carlos.navegador", Papel.NAVEGADOR, null, "3550308");
    protected static final UsuarioAutenticado LUCIA_GESTORA = new UsuarioAutenticado("lucia.gestora", Papel.GESTOR, null, "3550308");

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
        var propriedades = KafkaTestUtils.consumerProps(embeddedKafkaBroker, "teste-" + UUID.randomUUID(), false);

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