package br.com.fiap.laudoapi.infra.adapter.database.converter;

import jakarta.persistence.AttributeConverter;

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

public abstract class AesGcmConverter implements AttributeConverter<String, String> {

    private static final int TAMANHO_IV = 12;
    private static final int TAMANHO_TAG_BITS = 128;
    private static final String ALGORITMO = "AES/GCM/NoPadding";

    private final SecretKey chave;
    private final SecureRandom secureRandom = new SecureRandom();

    protected AesGcmConverter(String chaveBase64, String propriedade) {
        this.chave = new SecretKeySpec(ChaveBase64.decodificar(chaveBase64, propriedade), "AES");
    }

    @Override
    public String convertToDatabaseColumn(String valor) {
        if (valor == null) {
            return null;
        }

        try {
            var iv = new byte[TAMANHO_IV];
            secureRandom.nextBytes(iv);

            var cipher = Cipher.getInstance(ALGORITMO);
            cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG_BITS, iv));

            var textoCifrado = cipher.doFinal(valor.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(ByteBuffer.allocate(iv.length + textoCifrado.length).put(iv).put(textoCifrado).array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Não foi possível cifrar o valor!", ex);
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
            throw new IllegalStateException("Não foi possível decifrar o valor gravado!", ex);
        }
    }
}