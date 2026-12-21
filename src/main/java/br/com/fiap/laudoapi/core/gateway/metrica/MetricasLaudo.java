package br.com.fiap.laudoapi.core.gateway.metrica;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.TipoExame;

public interface MetricasLaudo {

    void registrarRecebimento(TipoExame tipoExame, Classificacao classificacao);
}