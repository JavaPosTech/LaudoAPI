package br.com.fiap.laudoapi.infra.adapter.database.repository.laudo;

import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.infra.adapter.database.entity.laudo.LaudoEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaudoSpecification {

    private LaudoSpecification() {}

    public static Specification<LaudoEntity> porFiltro(FiltroLaudos filtro) {
        List<Specification<LaudoEntity>> filtros = new ArrayList<>();

        adicionarIgual(filtros, "unidadeReferenciaCnes", filtro.unidadeReferenciaCnes());
        adicionarIgual(filtros, "municipioIbge", filtro.municipioIbge());
        adicionarIgual(filtros, "laboratorioCnes", filtro.laboratorioCnes());
        adicionarIgual(filtros, "situacao", filtro.situacao());
        adicionarIgual(filtros, "classificacao", filtro.classificacao());

        if (filtro.dataInicio() != null) {
            filtros.add(resultadoDesde(filtro.dataInicio()));
        }

        if (filtro.dataFim() != null) {
            filtros.add(resultadoAte(filtro.dataFim()));
        }

        return filtros.isEmpty() ? Specification.unrestricted() : Specification.allOf(filtros);
    }

    private static void adicionarIgual(List<Specification<LaudoEntity>> filtros, String campo, Object valor) {
        if (valor != null && !(valor instanceof String texto && texto.isBlank())) {
            filtros.add((root, query, builder) -> builder.equal(root.get(campo), valor));
        }
    }

    private static Specification<LaudoEntity> resultadoDesde(LocalDate data) {
        return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("dataResultado"), data);
    }

    private static Specification<LaudoEntity> resultadoAte(LocalDate data) {
        return (root, query, builder) -> builder.lessThanOrEqualTo(root.get("dataResultado"), data);
    }
}