package br.com.fiap.laudoapi.core.domain.laudo;

import br.com.fiap.laudoapi.core.domain.evento.AchadoClassificadoEvento;
import br.com.fiap.laudoapi.core.domain.evento.TipoEventoAchado;
import br.com.fiap.laudoapi.core.domain.regra.RegraClassificacao;
import br.com.fiap.laudoapi.core.enums.Classificacao;
import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.SituacaoLaudo;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
public class Laudo {

    private static final ZoneId FUSO_ZELO = ZoneId.of("America/Sao_Paulo");

    private final UUID id;
    private final String protocolo;
    private final String laboratorioCnes;
    private final Paciente paciente;
    private final TipoExame tipoExame;
    private final ResultadoExame resultado;
    private final LocalDate dataResultado;
    private final LocalDateTime dataRecebimento;
    private SituacaoLaudo situacao;
    private Classificacao classificacao;
    private String conduta;
    private UUID regraId;
    private LocalDateTime dataClassificacao;

    @Getter(AccessLevel.NONE)
    private final List<AchadoClassificadoEvento> eventosPendentes = new ArrayList<>();

    public Laudo(
            UUID id,
            String protocolo,
            String laboratorioCnes,
            Paciente paciente,
            TipoExame tipoExame,
            ResultadoExame resultado,
            LocalDate dataResultado,
            LocalDateTime dataRecebimento,
            SituacaoLaudo situacao,
            Classificacao classificacao,
            String conduta,
            UUID regraId,
            LocalDateTime dataClassificacao
    ) {
        validarObrigatorios(id, protocolo, laboratorioCnes, paciente, dataRecebimento, situacao);
        validarResultado(tipoExame, resultado);
        validarDataResultado(dataResultado);

        this.id = id;
        this.protocolo = protocolo.trim();
        this.laboratorioCnes = laboratorioCnes;
        this.paciente = paciente;
        this.tipoExame = tipoExame;
        this.resultado = resultado;
        this.dataResultado = dataResultado;
        this.dataRecebimento = dataRecebimento;
        this.situacao = situacao;
        this.classificacao = classificacao;
        this.conduta = conduta;
        this.regraId = regraId;
        this.dataClassificacao = dataClassificacao;
    }

    public static Laudo receber(
            String protocolo,
            String laboratorioCnes,
            Paciente paciente,
            TipoExame tipoExame,
            ResultadoExame resultado,
            LocalDate dataResultado
    ) {
        return new Laudo(
                UUID.randomUUID(),
                protocolo,
                laboratorioCnes,
                paciente,
                tipoExame,
                resultado,
                dataResultado,
                LocalDateTime.now(),
                SituacaoLaudo.RECEBIDO,
                null,
                null,
                null,
                null
        );
    }

    public boolean mesmoConteudo(Laudo outro) {
        return paciente.cns().equals(outro.paciente.cns())
                && paciente.municipioIbge().equals(outro.paciente.municipioIbge())
                && paciente.unidadeReferenciaCnes().equals(outro.paciente.unidadeReferenciaCnes())
                && tipoExame == outro.tipoExame
                && resultado == outro.resultado
                && dataResultado.equals(outro.dataResultado);
    }

    public void classificar(RegraClassificacao regra, LocalDateTime agora) {
        if (situacao != SituacaoLaudo.RECEBIDO) {
            throw new IllegalArgumentException("O laudo " + protocolo + " já foi classificado!");
        }

        if (regra.getTipoExame() != tipoExame || regra.getResultado() != resultado) {
            throw new IllegalArgumentException("A regra de " + regra.getTipoExame() + " com " + regra.getResultado() + " não serve para o laudo de " + tipoExame + " com " + resultado + "!");
        }

        if (!regra.vigenteEm(dataResultado)) {
            throw new IllegalArgumentException("A regra da versão " + regra.getVersao() + " não está vigente na data do resultado " + dataResultado + "!");
        }

        this.classificacao = regra.getClassificacao();
        this.conduta = regra.getConduta();
        this.regraId = regra.getId();
        this.dataClassificacao = agora;
        this.situacao = SituacaoLaudo.CLASSIFICADO;

        TipoEventoAchado.de(classificacao).ifPresent(tipo -> eventosPendentes.add(achado(tipo, regra, agora)));
    }

    public List<AchadoClassificadoEvento> eventosPendentes() {
        return List.copyOf(eventosPendentes);
    }

    public void limparEventos() {
        eventosPendentes.clear();
    }

    private AchadoClassificadoEvento achado(TipoEventoAchado tipo, RegraClassificacao regra, LocalDateTime agora) {
        return new AchadoClassificadoEvento(
                UUID.randomUUID(),
                tipo,
                1,
                agora.atZone(FUSO_ZELO).toOffsetDateTime().truncatedTo(ChronoUnit.SECONDS),
                id,
                protocolo,
                laboratorioCnes,
                new AchadoClassificadoEvento.PacienteAchado(paciente.cns(), paciente.municipioIbge(), paciente.unidadeReferenciaCnes()),
                tipoExame.getLinhaCuidado(),
                tipoExame,
                resultado,
                classificacao,
                conduta,
                regra.getPrazoMetaDias(),
                dataResultado,
                regra.getVersao()
        );
    }

    private void validarObrigatorios(
            UUID id,
            String protocolo,
            String laboratorioCnes,
            Paciente paciente,
            LocalDateTime dataRecebimento,
            SituacaoLaudo situacao
    ) {
        if (id == null) {
            throw new IllegalArgumentException("O ID do laudo é obrigatório!");
        }

        if (protocolo == null || protocolo.isBlank()) {
            throw new IllegalArgumentException("O protocolo do laudo é obrigatório!");
        }

        if (laboratorioCnes == null || laboratorioCnes.isBlank()) {
            throw new IllegalArgumentException("O CNES do laboratório é obrigatório!");
        }

        if (paciente == null) {
            throw new IllegalArgumentException("Os dados do paciente são obrigatórios!");
        }

        if (dataRecebimento == null) {
            throw new IllegalArgumentException("A data de recebimento do laudo é obrigatória!");
        }

        if (situacao == null) {
            throw new IllegalArgumentException("A situação do laudo é obrigatória!");
        }
    }

    private void validarResultado(TipoExame tipoExame, ResultadoExame resultado) {
        if (tipoExame == null) {
            throw new IllegalArgumentException("O tipo de exame é obrigatório!");
        }

        if (resultado == null) {
            throw new IllegalArgumentException("O resultado do exame é obrigatório!");
        }

        if (!resultado.compativelCom(tipoExame)) {
            throw new IllegalArgumentException("O resultado " + resultado + " não é válido para o exame " + tipoExame + "!");
        }
    }

    private void validarDataResultado(LocalDate dataResultado) {
        if (dataResultado == null) {
            throw new IllegalArgumentException("A data do resultado é obrigatória!");
        }

        if (dataResultado.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data do resultado não pode estar no futuro!");
        }
    }
}