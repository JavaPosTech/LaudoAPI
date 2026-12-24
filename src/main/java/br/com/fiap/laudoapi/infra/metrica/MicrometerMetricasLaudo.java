package br.com.fiap.laudoapi.infra.metrica;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.core.gateway.metrica.MetricasLaudo;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MicrometerMetricasLaudo implements MetricasLaudo {

    private final MeterRegistry meterRegistry;

    @Override
    public void registrarRecebimento(TipoExame tipoExame, Classificacao classificacao) {
        Counter.builder("zelo.laudos.recebidos")
                .description("Laudos novos recebidos pela LaudoAPI, por tipo de exame e classificação")
                .tag("tipo_exame", tipoExame.name())
                .tag("classificacao", classificacao != null ? classificacao.name() : "SEM_REGRA")
                .register(meterRegistry)
                .increment();
    }
}