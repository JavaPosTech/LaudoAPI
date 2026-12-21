package br.com.fiap.laudoapi.infra.config.bean.regra;

import br.com.fiap.laudoapi.core.controller.regra.RegraController;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import br.com.fiap.laudoapi.core.usecase.regra.listar.ListarRegrasUseCase;
import br.com.fiap.laudoapi.core.usecase.regra.versionar.CriarVersaoRegrasUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class RegraBean {

    @Bean
    public ListarRegrasUseCase listarRegrasUseCase(RegraClassificacaoGateway regraClassificacaoGateway) {
        return new ListarRegrasUseCase(regraClassificacaoGateway);
    }

    @Bean
    public CriarVersaoRegrasUseCase criarVersaoRegrasUseCase(Clock clock, RegraClassificacaoGateway regraClassificacaoGateway) {
        return new CriarVersaoRegrasUseCase(clock, regraClassificacaoGateway);
    }

    @Bean
    public RegraController regraController(ListarRegrasUseCase listarRegrasUseCase, CriarVersaoRegrasUseCase criarVersaoRegrasUseCase) {
        return new RegraController(listarRegrasUseCase, criarVersaoRegrasUseCase);
    }
}