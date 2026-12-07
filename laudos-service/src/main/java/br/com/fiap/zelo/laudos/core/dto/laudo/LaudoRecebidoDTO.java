package br.com.fiap.zelo.laudos.core.dto.laudo;

import br.com.fiap.zelo.laudos.core.enums.SituacaoLaudo;

import java.util.UUID;

public record LaudoRecebidoDTO(

        UUID laudoId,

        SituacaoLaudo situacao

) {}