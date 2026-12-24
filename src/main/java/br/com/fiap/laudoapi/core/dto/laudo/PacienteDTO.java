package br.com.fiap.laudoapi.core.dto.laudo;

import br.com.fiap.laudoapi.core.domain.laudo.Paciente;

public record PacienteDTO(

        String cnsMascarado,

        String municipioIbge,

        String unidadeReferenciaCnes

) {
    public static PacienteDTO de(Paciente paciente) {
        return new PacienteDTO(
                paciente.cnsMascarado(),
                paciente.municipioIbge(),
                paciente.unidadeReferenciaCnes()
        );
    }
}