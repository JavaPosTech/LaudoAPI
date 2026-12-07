package br.com.fiap.zelo.laudos.infra.adapter.database.entity.regra;

import br.com.fiap.zelo.laudos.core.enums.Classificacao;
import br.com.fiap.zelo.laudos.core.enums.ResultadoExame;
import br.com.fiap.zelo.laudos.core.enums.TipoExame;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "regra_classificacao", schema = "laudos")
public class RegraClassificacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private Integer versao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_exame", nullable = false, length = 40)
    private TipoExame tipoExame;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ResultadoExame resultado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Classificacao classificacao;

    @Column(nullable = false)
    private String conduta;

    @Column(name = "prazo_meta_dias")
    private Integer prazoMetaDias;

    @Column(name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    @Column(name = "vigente_ate")
    private LocalDate vigenteAte;

    @Column(name = "data_criacao", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dataCriacao;
}