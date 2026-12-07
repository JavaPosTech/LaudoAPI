package br.com.fiap.zelo.laudos.infra.config.bean.laudo;

import br.com.fiap.zelo.laudos.core.controller.laudo.LaudoController;
import br.com.fiap.zelo.laudos.core.gateway.laudo.LaudoGateway;
import br.com.fiap.zelo.laudos.core.usecase.laudo.salvar.SalvarLaudoUseCase;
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