package br.com.fiap.laudoapi.infra.adapter.mapper.regra;

import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.infra.adapter.database.entity.regra.RegraClassificacaoEntity;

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
}