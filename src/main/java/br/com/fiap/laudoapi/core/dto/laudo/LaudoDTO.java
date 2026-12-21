package br.com.fiap.laudoapi.core.dto.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.LinhaCuidado;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LaudoDTO(

        UUID laudoId,

        String protocolo,

        String laboratorioCnes,

        PacienteDTO paciente,

        LinhaCuidado linhaCuidado,

        TipoExame tipoExame,

        ResultadoExame resultado,

        LocalDate dataResultado,

        LocalDateTime dataRecebimento,

        SituacaoLaudo situacao,

        Classificacao classificacao,

        String conduta,

        UUID regraId,

        LocalDateTime dataClassificacao

) {
    public static LaudoDTO de(Laudo laudo) {
        return new LaudoDTO(
                laudo.getId(),
                laudo.getProtocolo(),
                laudo.getLaboratorioCnes(),
                PacienteDTO.de(laudo.getPaciente()),
                laudo.getTipoExame().getLinhaCuidado(),
                laudo.getTipoExame(),
                laudo.getResultado(),
                laudo.getDataResultado(),
                laudo.getDataRecebimento(),
                laudo.getSituacao(),
                laudo.getClassificacao(),
                laudo.getConduta(),
                laudo.getRegraId(),
                laudo.getDataClassificacao()
        );
    }
}