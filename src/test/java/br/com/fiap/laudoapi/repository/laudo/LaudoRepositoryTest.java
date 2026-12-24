package br.com.fiap.laudoapi.repository.laudo;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.core.dto.laudo.FiltroLaudos;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsHash;
import br.com.fiap.laudoapi.infra.adapter.database.entity.laudo.LaudoEntity;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoRepository;
import br.com.fiap.laudoapi.infra.adapter.database.repository.laudo.LaudoSpecification;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@SpringBootTest
class LaudoRepositoryTest extends AbstractTest {

    @Autowired
    private CnsHash cnsHash;

    @Autowired
    private LaudoRepository laudoRepository;

    @Test
    void findByLaboratorioCnesAndProtocoloTest() {
        var laudo = Assertions.assertDoesNotThrow(() -> laudoRepository.findByLaboratorioCnesAndProtocolo("0000002", "LAB-2026-000001"));

        Assertions.assertTrue(laudo.isPresent());
        Assertions.assertTrue(laudoRepository.findByLaboratorioCnesAndProtocolo("0000003", "LAB-2026-000001").isEmpty());
    }

    @Test
    void findAllComSpecificationTest() {
        var dataResultado = laudoRepository.findAll()
                .stream()
                .map(LaudoEntity::getDataResultado)
                .min(Comparator.naturalOrder())
                .orElse(LocalDate.now())
                .minusDays(20);

        var idLaudo = laudoRepository.save(laudoDeOutraUnidade(dataResultado)).getId();

        var filtros = List.of(
                new FiltroLaudos("0000009", null, null, null, null, null, null),
                new FiltroLaudos(null, "3304557", null, null, null, null, null),
                new FiltroLaudos(null, null, "0000003", null, null, null, null),
                new FiltroLaudos(null, null, null, SituacaoLaudo.CLASSIFICADO, null, null, null),
                new FiltroLaudos(null, null, null, null, Classificacao.CRITICO, null, null),
                new FiltroLaudos(null, null, null, null, null, dataResultado, dataResultado),
                new FiltroLaudos(null, null, null, null, null, null, dataResultado));

        filtros.forEach(filtro -> {
            var laudos = laudoRepository.findAll(LaudoSpecification.porFiltro(filtro));

            Assertions.assertEquals(1, laudos.size(), filtro.toString());
            Assertions.assertEquals(idLaudo, laudos.getFirst().getId(), filtro.toString());
        });

        var laudosDaUnidade = laudoRepository.findAll(LaudoSpecification.porFiltro(new FiltroLaudos("0000001", null, null, null, null, null, null)));

        Assertions.assertEquals(2, laudosDaUnidade.size());
        Assertions.assertTrue(laudosDaUnidade.stream().noneMatch(laudo -> laudo.getId().equals(idLaudo)));
        Assertions.assertEquals(3, laudoRepository.findAll(LaudoSpecification.porFiltro(new FiltroLaudos("", null, null, null, null, null, null))).size());
    }

    private LaudoEntity laudoDeOutraUnidade(LocalDate dataResultado) {
        var laudo = new LaudoEntity();

        laudo.setId(UUID.randomUUID());
        laudo.setProtocolo("LAB-2026-007777");
        laudo.setLaboratorioCnes("0000003");
        laudo.setPacienteCns("700000000000077");
        laudo.setPacienteCnsHash(cnsHash.calcular("700000000000077"));
        laudo.setMunicipioIbge("3304557");
        laudo.setUnidadeReferenciaCnes("0000009");
        laudo.setTipoExame(TipoExame.CITOPATOLOGICO);
        laudo.setResultado(ResultadoExame.CITOLOGIA_HSIL);
        laudo.setDataResultado(dataResultado);
        laudo.setDataRecebimento(LocalDateTime.now());
        laudo.setSituacao(SituacaoLaudo.CLASSIFICADO);
        laudo.setClassificacao(Classificacao.CRITICO);
        laudo.setConduta("Encaminhar para colposcopia.");
        laudo.setDataClassificacao(LocalDateTime.now());

        return laudo;
    }
}