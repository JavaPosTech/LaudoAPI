package br.com.fiap.laudoapi.infra.adapter.mapper.fhir;

import br.com.fiap.laudoapi.core.enums.ResultadoExame;
import br.com.fiap.laudoapi.core.enums.TipoExame;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.LaudoRequest;
import br.com.fiap.laudoapi.infra.controller.dto.laudo.PacienteRequest;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Coding;
import org.hl7.fhir.r4.model.DiagnosticReport;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.Reference;

import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;

public class DiagnosticReportMapper {

    private DiagnosticReportMapper() {}

    public static LaudoRequest toRequest(DiagnosticReport report) {
        if (report.getStatus() != DiagnosticReport.DiagnosticReportStatus.FINAL) {
            throw new IllegalArgumentException("Só é possível receber DiagnosticReport com status final!");
        }

        var paciente = paciente(report);

        return new LaudoRequest(
                report.getIdentifierFirstRep().getValue(),
                cnes(report.getPerformer()),
                new PacienteRequest(cns(paciente), paciente.getAddressFirstRep().getCity(), cnes(paciente.getGeneralPractitioner())),
                tipoExame(codigo(List.of(report.getCode()), "urn:zelo:CodeSystem:tipo-exame")),
                resultado(codigo(report.getConclusionCode(), "urn:zelo:CodeSystem:resultado-exame")),
                report.getIssued() != null ? report.getIssued().toInstant().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate() : null
        );
    }

    private static Patient paciente(DiagnosticReport report) {
        if (report.getSubject().getResource() instanceof Patient paciente) {
            return paciente;
        }

        return report.getContained()
                .stream()
                .filter(Patient.class::isInstance)
                .map(Patient.class::cast)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("O DiagnosticReport precisa trazer o Patient em contained, referenciado em subject!"));
    }

    private static String cns(Patient paciente) {
        return paciente.getIdentifier()
                .stream()
                .filter(identificador -> "http://rnds.saude.gov.br/fhir/r4/NamingSystem/cns".equals(identificador.getSystem()))
                .map(Identifier::getValue)
                .findFirst()
                .orElse(null);
    }

    private static String cnes(List<Reference> referencias) {
        return referencias.stream()
                .map(Reference::getIdentifier)
                .filter(identificador -> "http://rnds.saude.gov.br/fhir/r4/NamingSystem/cnes".equals(identificador.getSystem()))
                .map(Identifier::getValue)
                .findFirst()
                .orElse(null);
    }

    private static String codigo(List<CodeableConcept> conceitos, String sistema) {
        return conceitos.stream()
                .flatMap(conceito -> conceito.getCoding().stream())
                .filter(coding -> sistema.equals(coding.getSystem()))
                .map(Coding::getCode)
                .findFirst()
                .orElse(null);
    }

    private static TipoExame tipoExame(String codigo) {
        if (codigo == null) {
            return null;
        }

        return Arrays.stream(TipoExame.values())
                .filter(tipo -> tipo.name().equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("O tipo de exame " + codigo + " não é reconhecido!"));
    }

    private static ResultadoExame resultado(String codigo) {
        if (codigo == null) {
            return null;
        }

        return Arrays.stream(ResultadoExame.values())
                .filter(resultado -> resultado.name().equals(codigo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("O resultado de exame " + codigo + " não é reconhecido!"));
    }
}