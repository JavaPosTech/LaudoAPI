package br.com.fiap.laudoapi.infra.adapter.mapper.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Laudo;
import br.com.fiap.laudoapi.core.domain.laudo.Paciente;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.infra.adapter.database.entity.laudo.LaudoEntity;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.FiltroLaudosRequest;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.LaudoRequest;

public class LaudoMapper {

    private LaudoMapper() {}

    public static Laudo toDomain(LaudoRequest request) {
        var paciente = new Paciente(
                request.paciente().cns(),
                request.paciente().municipioIbge(),
                request.paciente().unidadeReferenciaCnes()
        );

        return Laudo.receber(
                request.protocolo(),
                request.laboratorioCnes(),
                paciente,
                request.tipoExame(),
                request.resultado(),
                request.dataResultado()
        );
    }

    public static FiltroLaudos toFiltro(FiltroLaudosRequest request) {
        return new FiltroLaudos(
                request.unidade(),
                request.municipio(),
                request.laboratorio(),
                request.situacao(),
                request.classificacao(),
                request.dataInicio(),
                request.dataFim()
        );
    }

    public static Laudo toDomain(LaudoEntity entity) {
        var paciente = new Paciente(
                entity.getPacienteCns(),
                entity.getMunicipioIbge(),
                entity.getUnidadeReferenciaCnes()
        );

        return new Laudo(
                entity.getId(),
                entity.getProtocolo(),
                entity.getLaboratorioCnes(),
                paciente,
                entity.getTipoExame(),
                entity.getResultado(),
                entity.getDataResultado(),
                entity.getDataRecebimento(),
                entity.getSituacao(),
                entity.getClassificacao(),
                entity.getConduta(),
                entity.getRegraId(),
                entity.getDataClassificacao()
        );
    }

    public static LaudoEntity toEntity(Laudo laudo, String pacienteCnsHash) {
        var entity = new LaudoEntity();

        entity.setId(laudo.getId());
        entity.setProtocolo(laudo.getProtocolo());
        entity.setLaboratorioCnes(laudo.getLaboratorioCnes());
        entity.setPacienteCns(laudo.getPaciente().cns());
        entity.setPacienteCnsHash(pacienteCnsHash);
        entity.setMunicipioIbge(laudo.getPaciente().municipioIbge());
        entity.setUnidadeReferenciaCnes(laudo.getPaciente().unidadeReferenciaCnes());
        entity.setTipoExame(laudo.getTipoExame());
        entity.setResultado(laudo.getResultado());
        entity.setDataResultado(laudo.getDataResultado());
        entity.setDataRecebimento(laudo.getDataRecebimento());
        entity.setSituacao(laudo.getSituacao());
        entity.setClassificacao(laudo.getClassificacao());
        entity.setConduta(laudo.getConduta());
        entity.setRegraId(laudo.getRegraId());
        entity.setDataClassificacao(laudo.getDataClassificacao());

        return entity;
    }
}