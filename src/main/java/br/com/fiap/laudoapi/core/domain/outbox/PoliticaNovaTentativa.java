package br.com.fiap.laudoapi.core.domain.outbox;

import java.time.LocalDateTime;

public class PoliticaNovaTentativa {

    private PoliticaNovaTentativa() {}

    public static LocalDateTime proximaTentativa(int tentativas, LocalDateTime agora) {
        return agora.plusSeconds(Math.min(1L << Math.min(tentativas, 30), 300L));
    }

    public static boolean esgotou(int tentativas) {
        return tentativas >= 10;
    }

    public static String resumirErro(String erro) {
        var texto = erro == null || erro.isBlank() ? "Falha sem mensagem!" : erro;

        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }
}