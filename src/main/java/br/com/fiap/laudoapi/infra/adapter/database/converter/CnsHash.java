package br.com.fiap.laudoapi.infra.adapter.database.converter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

@Component
public class CnsHash {

    private static final String ALGORITMO = "HmacSHA256";

    private final SecretKeySpec chave;

    public CnsHash(@Value("${zelo.cns.chave-hash}") String chaveBase64) {
        this.chave = new SecretKeySpec(ChaveBase64.decodificar(chaveBase64, "zelo.cns.chave-hash"), ALGORITMO);
    }

    public String calcular(String cns) {
        try {
            var mac = Mac.getInstance(ALGORITMO);
            mac.init(chave);

            return HexFormat.of().formatHex(mac.doFinal(cns.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Não foi possível calcular o hash do CNS!", ex);
        }
    }
}