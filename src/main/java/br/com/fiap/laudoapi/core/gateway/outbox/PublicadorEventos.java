package br.com.fiap.laudoapi.core.gateway.outbox;

public interface PublicadorEventos {

    void publicar(String topico, String chave, String tipo, String payload);
}