package br.com.fiap.laudoapi.core.exceptions;

public class VersaoFuturaJaExisteException extends RuntimeException {

    public VersaoFuturaJaExisteException(String mensagem) {
        super(mensagem);
    }
}