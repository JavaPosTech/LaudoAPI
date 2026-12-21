package br.com.fiap.laudoapi.infra.adapter.database.converter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PayloadCriptografadoConverter extends AesGcmConverter {

    public PayloadCriptografadoConverter(@Value("${zelo.cns.chave}") String chaveBase64) {
        super(chaveBase64, "zelo.cns.chave");
    }
}