package br.com.fiap.laudoapi.infra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
@Profile({"dev", "prod"})
public class DataBaseConfig {

    @Value("${DATABASE_IP:localhost}")
    private String ip;

    @Value("${DATABASE_PORT:8750}")
    private String porta;

    @Value("${DATABASE_NAME:laudoapi}")
    private String nome;

    @Value("${DATABASE_USER:postgres}")
    private String usuario;

    @Value("${DATABASE_PASSWORD:laudoapi@2026}")
    private String senha;

    @Bean
    public DataSource dataSource() {
        DataSourceBuilder<?> dataSourceBuilder = DataSourceBuilder.create();

        dataSourceBuilder.driverClassName("org.postgresql.Driver");
        dataSourceBuilder.url(String.format("jdbc:postgresql://%s:%s/%s", ip, porta, nome));
        dataSourceBuilder.username(usuario);
        dataSourceBuilder.password(senha);

        return dataSourceBuilder.build();
    }
}