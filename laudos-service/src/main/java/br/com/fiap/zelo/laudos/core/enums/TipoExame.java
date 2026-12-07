package br.com.fiap.zelo.laudos.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoExame {

    DNA_HPV(LinhaCuidado.COLO_UTERO),
    CITOPATOLOGICO(LinhaCuidado.COLO_UTERO),
    ANATOMOPATOLOGICO_COLO(LinhaCuidado.COLO_UTERO),
    MAMOGRAFIA_RASTREAMENTO(LinhaCuidado.MAMA),
    MAMOGRAFIA_DIAGNOSTICA(LinhaCuidado.MAMA),
    ANATOMOPATOLOGICO_MAMA(LinhaCuidado.MAMA);

    private final LinhaCuidado linhaCuidado;
}