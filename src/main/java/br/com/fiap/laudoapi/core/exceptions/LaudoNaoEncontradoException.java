package br.com.fiap.laudoapi.core.exceptions;

public class LaudoNaoEncontradoException extends RuntimeException {

    public LaudoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}