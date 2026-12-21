package br.com.fiap.laudoapi.core.domain.evento;

import br.com.fiap.laudoapi.core.enums.Classificacao;

import java.util.Optional;

public enum TipoEventoAchado {

    AchadoCritico,
    AchadoAtencao,
    DiagnosticoConfirmado;

    public static Optional<TipoEventoAchado> de(Classificacao classificacao) {
        return switch (classificacao) {
            case CRITICO -> Optional.of(AchadoCritico);
            case ATENCAO -> Optional.of(AchadoAtencao);
            case DIAGNOSTICO -> Optional.of(DiagnosticoConfirmado);
            case ROTINA -> Optional.empty();
        };
    }
}