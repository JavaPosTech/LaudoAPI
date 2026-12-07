package br.com.fiap.laudoapi.infra.config.bean.laudo;

import br.com.fiap.laudoapi.core.controller.laudo.LaudoController;
import br.com.fiap.laudoapi.core.gateway.laudo.LaudoGateway;
import br.com.fiap.laudoapi.core.usecase.laudo.salvar.SalvarLaudoUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LaudoBean {

    @Bean
    public SalvarLaudoUseCase salvarLaudoUseCase(LaudoGateway laudoGateway) {
        return new SalvarLaudoUseCase(laudoGateway);
    }

    @Bean
    public LaudoController laudoController(SalvarLaudoUseCase salvarLaudoUseCase) {
        return new LaudoController(salvarLaudoUseCase);
    }
}