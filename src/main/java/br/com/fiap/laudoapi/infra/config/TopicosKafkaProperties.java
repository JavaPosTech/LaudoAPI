package br.com.fiap.laudoapi.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "zelo.kafka.topicos")
public record TopicosKafkaProperties(

        String achados

) {}