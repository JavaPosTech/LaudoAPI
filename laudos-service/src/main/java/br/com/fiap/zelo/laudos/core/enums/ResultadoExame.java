package br.com.fiap.zelo.laudos.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Set;

@Getter
@RequiredArgsConstructor
public enum ResultadoExame {

    HPV_NAO_DETECTADO(Set.of(TipoExame.DNA_HPV)),
    HPV_16_18_DETECTADO(Set.of(TipoExame.DNA_HPV)),
    HPV_OUTROS_DETECTADO(Set.of(TipoExame.DNA_HPV)),

    CITOLOGIA_NEGATIVA(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_ASC_US(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_LSIL(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_ASC_H(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_AGC(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_HSIL(Set.of(TipoExame.CITOPATOLOGICO)),
    CITOLOGIA_CARCINOMA(Set.of(TipoExame.CITOPATOLOGICO)),

    BI_RADS_0(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),
    BI_RADS_1(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),
    BI_RADS_2(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),
    BI_RADS_3(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),
    BI_RADS_4(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),
    BI_RADS_5(Set.of(TipoExame.MAMOGRAFIA_RASTREAMENTO, TipoExame.MAMOGRAFIA_DIAGNOSTICA)),

    ANATOMOPATOLOGICO_BENIGNO(Set.of(TipoExame.ANATOMOPATOLOGICO_COLO, TipoExame.ANATOMOPATOLOGICO_MAMA)),
    ANATOMOPATOLOGICO_MALIGNO(Set.of(TipoExame.ANATOMOPATOLOGICO_COLO, TipoExame.ANATOMOPATOLOGICO_MAMA));

    private final Set<TipoExame> tiposExame;

    public boolean compativelCom(TipoExame tipoExame) {
        return tiposExame.contains(tipoExame);
    }
}