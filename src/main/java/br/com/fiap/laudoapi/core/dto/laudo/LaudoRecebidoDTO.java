package br.com.fiap.laudoapi.core.dto.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;

import java.util.UUID;

public record LaudoRecebidoDTO(

        UUID laudoId,

        SituacaoLaudo situacao,

        Classificacao classificacao,

        boolean reenvio

) {
    public static LaudoRecebidoDTO de(Laudo laudo, boolean reenvio) {
        return new LaudoRecebidoDTO(laudo.getId(), laudo.getSituacao(), laudo.getClassificacao(), reenvio);
    }
}