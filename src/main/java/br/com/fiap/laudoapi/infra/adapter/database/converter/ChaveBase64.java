package br.com.fiap.laudoapi.infra.adapter.database.converter;

import java.util.Base64;

public class ChaveBase64 {

    private ChaveBase64() {}

    public static byte[] decodificar(String chaveBase64, String propriedade) {
        if (chaveBase64 == null || chaveBase64.isBlank()) {
            throw new IllegalStateException("A propriedade " + propriedade + " não foi configurada!");
        }

        try {
            var chave = Base64.getDecoder().decode(chaveBase64.trim());

            if (chave.length != 32) {
                throw new IllegalStateException("A propriedade " + propriedade + " deve ter 32 bytes em Base64 (gere com openssl rand -base64 32)!");
            }

            return chave;
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("A propriedade " + propriedade + " não está em Base64!", ex);
        }
    }
}