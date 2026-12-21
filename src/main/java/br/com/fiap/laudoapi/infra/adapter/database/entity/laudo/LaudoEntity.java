package br.com.fiap.laudoapi.infra.adapter.database.entity.laudo;

import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsCriptografadoConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "laudo", schema = "laudos")
public class LaudoEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 60)
    private String protocolo;

    @Column(name = "laboratorio_cnes", nullable = false, length = 7)
    private String laboratorioCnes;

    @Convert(converter = CnsCriptografadoConverter.class)
    @Column(name = "paciente_cns", nullable = false)
    private String pacienteCns;

    @Column(name = "paciente_cns_hash", nullable = false, length = 64)
    private String pacienteCnsHash;

    @Column(name = "municipio_ibge", nullable = false, length = 7)
    private String municipioIbge;

    @Column(name = "unidade_referencia_cnes", nullable = false, length = 7)
    private String unidadeReferenciaCnes;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_exame", nullable = false, length = 40)
    private TipoExame tipoExame;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ResultadoExame resultado;

    @Column(name = "data_resultado", nullable = false)
    private LocalDate dataResultado;

    @Column(name = "data_recebimento", nullable = false)
    private LocalDateTime dataRecebimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoLaudo situacao;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Classificacao classificacao;

    private String conduta;

    @Column(name = "id_regra")
    private UUID regraId;

    @Column(name = "data_classificacao")
    private LocalDateTime dataClassificacao;
}