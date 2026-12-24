package br.com.fiap.laudoapi.infra.config.bean.laudo;

import br.com.fiap.laudoapi.core.controller.laudo.LaudoController;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.core.gateway.metrica.MetricasLaudo;
import br.com.fiap.laudoapi.core.gateway.regra.RegraClassificacaoGateway;
import br.com.fiap.laudoapi.core.usecase.laudo.buscar.BuscarLaudoUseCase;
import br.com.fiap.laudoapi.core.usecase.laudo.listar.ListarLaudosUseCase;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class LaudoBean {

    @Bean
    public SalvarLaudoUseCase salvarLaudoUseCase(Clock clock, LaudoGateway laudoGateway, MetricasLaudo metricasLaudo, RegraClassificacaoGateway regraClassificacaoGateway) {
        return new SalvarLaudoUseCase(clock, laudoGateway, metricasLaudo, regraClassificacaoGateway);
    }

    @Bean
    public BuscarLaudoUseCase buscarLaudoUseCase(LaudoGateway laudoGateway) {
        return new BuscarLaudoUseCase(laudoGateway);
    }

    @Bean
    public ListarLaudosUseCase listarLaudosUseCase(LaudoGateway laudoGateway) {
        return new ListarLaudosUseCase(laudoGateway);
    }

    @Bean
    public LaudoController laudoController(BuscarLaudoUseCase buscarLaudoUseCase, SalvarLaudoUseCase salvarLaudoUseCase, ListarLaudosUseCase listarLaudosUseCase) {
        return new LaudoController(buscarLaudoUseCase, salvarLaudoUseCase, listarLaudosUseCase);
    }
}