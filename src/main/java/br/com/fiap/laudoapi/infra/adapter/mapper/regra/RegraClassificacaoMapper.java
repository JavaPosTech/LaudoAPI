package br.com.fiap.laudoapi.infra.adapter.mapper.regra;

import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.dto.regra.AlteracaoRegraDTO;
import br.com.fiap.laudoapi.infra.adapter.database.entity.regra.RegraClassificacaoEntity;
import br.com.fiap.laudoapi.infra.controller.dto.regra.AlteracaoRegraRequest;

public class RegraClassificacaoMapper {

    private RegraClassificacaoMapper() {}

    public static RegraClassificacao toDomain(RegraClassificacaoEntity entity) {
        return new RegraClassificacao(
                entity.getId(),
                entity.getVersao(),
                entity.getTipoExame(),
                entity.getResultado(),
                entity.getClassificacao(),
                entity.getConduta(),
                entity.getPrazoMetaDias(),
                entity.getVigenteDesde(),
                entity.getVigenteAte()
        );
    }

    public static RegraClassificacaoEntity toEntity(RegraClassificacao regra) {
        var entity = new RegraClassificacaoEntity();

        entity.setId(regra.getId());
        entity.setVersao(regra.getVersao());
        entity.setTipoExame(regra.getTipoExame());
        entity.setResultado(regra.getResultado());
        entity.setClassificacao(regra.getClassificacao());
        entity.setConduta(regra.getConduta());
        entity.setPrazoMetaDias(regra.getPrazoMetaDias());
        entity.setVigenteDesde(regra.getVigenteDesde());
        entity.setVigenteAte(regra.getVigenteAte());

        return entity;
    }

    public static AlteracaoRegraDTO toAlteracao(AlteracaoRegraRequest request) {
        return new AlteracaoRegraDTO(
                request.tipoExame(),
                request.resultado(),
                request.classificacao(),
                request.conduta(),
                request.prazoMetaDias()
        );
    }
}