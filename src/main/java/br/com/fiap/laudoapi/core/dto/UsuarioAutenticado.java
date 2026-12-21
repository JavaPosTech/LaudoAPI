package br.com.fiap.laudoapi.core.dto;

import br.com.fiap.laudoapi.core.enums.Papel;

public record UsuarioAutenticado(

        String login,

        Papel papel,

        String cnes,

        String municipioIbge

) {}