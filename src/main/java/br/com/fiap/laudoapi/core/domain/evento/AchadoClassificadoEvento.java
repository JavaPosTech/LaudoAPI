package br.com.fiap.laudoapi.core.domain.evento;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.LinhaCuidado;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AchadoClassificadoEvento(

        UUID eventoId,

        TipoEventoAchado tipo,

        int versao,

        OffsetDateTime ocorridoEm,

        UUID laudoId,

        String protocolo,

        String laboratorioCnes,

        PacienteAchado paciente,

        LinhaCuidado linhaCuidado,

        TipoExame tipoExame,

        ResultadoExame resultado,

        Classificacao classificacao,

        String conduta,

        Integer prazoMetaDias,

        LocalDate dataResultado,

        int regraVersao

) {
    public record PacienteAchado(

            String cns,

            String municipioIbge,

            String unidadeReferenciaCnes

    ) {
        @Override
        public String toString() {
            return "PacienteAchado[cns=***" + cns.substring(Math.max(0, cns.length() - 4)) + ", municipioIbge=" + municipioIbge + ", unidadeReferenciaCnes=" + unidadeReferenciaCnes + "]";
        }
    }
}