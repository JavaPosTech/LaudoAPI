package br.com.fiap.laudoapi.core.exceptions;

public class PublicacaoEventoException extends RuntimeException {

    public PublicacaoEventoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}