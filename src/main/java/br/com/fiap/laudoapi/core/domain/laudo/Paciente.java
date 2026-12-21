package br.com.fiap.laudoapi.core.domain.laudo;

public record Paciente(

        String cns,

        String municipioIbge,

        String unidadeReferenciaCnes

) {
    public Paciente {
        if (cns == null || cns.isBlank()) {
            throw new IllegalArgumentException("O CNS do paciente é obrigatório!");
        }

        if (municipioIbge == null || municipioIbge.isBlank()) {
            throw new IllegalArgumentException("O município do paciente é obrigatório!");
        }

        if (unidadeReferenciaCnes == null || unidadeReferenciaCnes.isBlank()) {
            throw new IllegalArgumentException("A unidade de referência do paciente é obrigatória!");
        }
    }

    public String cnsMascarado() {
        return "***" + cns.substring(Math.max(0, cns.length() - 4));
    }

    @Override
    public String toString() {
        return "Paciente[cns=" + cnsMascarado() + ", municipioIbge=" + municipioIbge + ", unidadeReferenciaCnes=" + unidadeReferenciaCnes + "]";
    }
}