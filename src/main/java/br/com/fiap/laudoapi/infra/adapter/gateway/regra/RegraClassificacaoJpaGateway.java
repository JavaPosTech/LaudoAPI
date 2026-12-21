package br.com.fiap.laudoapi.infra.adapter.gateway.regra;

import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import br.com.fiap.laudoapi.infra.adapter.database.repository.regra.RegraClassificacaoRepository;
import br.com.fiap.laudoapi.infra.adapter.mapper.regra.RegraClassificacaoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RegraClassificacaoJpaGateway implements RegraClassificacaoGateway {

    private final RegraClassificacaoRepository regraClassificacaoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RegraClassificacao> findVigentesEm(LocalDate data) {
        return regraClassificacaoRepository.findVigentesEm(data)
                .stream()
                .map(RegraClassificacaoMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RegraClassificacao> findVigente(TipoExame tipoExame, ResultadoExame resultado, LocalDate data) {
        return regraClassificacaoRepository.findVigente(tipoExame, resultado, data)
                .map(RegraClassificacaoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public int buscarMaiorVersao() {
        return regraClassificacaoRepository.buscarMaiorVersao();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeVersaoFutura(LocalDate hoje) {
        return regraClassificacaoRepository.existsByVigenteDesdeAfter(hoje);
    }

    @Override
    @Transactional
    public void criarVersao(List<RegraClassificacao> novas, int versaoAnterior, LocalDate fimAnterior) {
        regraClassificacaoRepository.encerrarVersao(versaoAnterior, fimAnterior);
        regraClassificacaoRepository.saveAllAndFlush(novas.stream().map(RegraClassificacaoMapper::toEntity).toList());
    }
}