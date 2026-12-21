package br.com.fiap.laudoapi.core.dto;

import java.util.List;
import java.util.function.Function;

public record PaginaDTO<T>(

        List<T> conteudo,

        int pagina,

        int tamanho,

        long totalElementos,

        int totalPaginas

) {
    public <R> PaginaDTO<R> map(Function<T, R> conversor) {
        return new PaginaDTO<>(conteudo.stream().map(conversor).toList(), pagina, tamanho, totalElementos, totalPaginas);
    }
}