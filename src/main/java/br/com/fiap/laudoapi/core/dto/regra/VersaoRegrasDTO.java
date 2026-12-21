package br.com.fiap.laudoapi.core.dto.regra;

import java.time.LocalDate;

public record VersaoRegrasDTO(

        int versao,

        LocalDate vigenteDesde,

        int totalRegras,

        int alteradas

) {}