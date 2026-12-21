package br.com.fiap.laudoapi.infra.adapter.database.converter;

import jakarta.persistence.AttributeConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Component
public class CnsCriptografadoConverter implements AttributeConverter<String, String> {

    private static final int TAMANHO_IV = 12;
    private static final int TAMANHO_TAG_BITS = 128;
    private static final String ALGORITMO = "AES/GCM/NoPadding";

    private final SecretKey chave;
    private final SecureRandom secureRandom = new SecureRandom();

    public CnsCriptografadoConverter(@Value("${zelo.cns.chave}") String chaveBase64) {
        this.chave = new SecretKeySpec(ChaveBase64.decodificar(chaveBase64, "zelo.cns.chave"), "AES");
    }

    @Override
    public String convertToDatabaseColumn(String cns) {
        if (cns == null) {
            return null;
        }

        try {
            var iv = new byte[TAMANHO_IV];
            secureRandom.nextBytes(iv);

            var cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));

            var textoCifrado = cipher.doFinal(cns.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + textoCifrado.length).put(iv).put(textoCifrado).array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Não foi possível cifrar o CNS!", ex);
        }
    }

    @Override
    public String convertToEntityAttribute(String valorGravado) {
        if (valorGravado == null) {
            return null;
        }

        try {
            var bytes = Base64.getDecoder().decode(valorGravado);

            var cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG_BITS, bytes, 0, TAMANHO_IV));

            return new String(cipher.doFinal(Arrays.copyOfRange(bytes, TAMANHO_IV, bytes.length)), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("Não foi possível decifrar o CNS gravado!", ex);
        }
    }
}