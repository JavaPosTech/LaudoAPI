package br.com.fiap.laudoapi.infra.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic topicoAchadosClassificados(TopicosKafkaProperties topicosKafkaProperties) {
        return TopicBuilder.name(topicosKafkaProperties.achados())
                .partitions(3)
                .replicas(1)
                .build();
    }
}