package br.com.fiap.laudoapi.infra.config;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.parser.StrictErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FhirConfig {

    @Bean
    public FhirContext fhirContext() {
        var fhirContext = FhirContext.forR4();
        fhirContext.setParserErrorHandler(new StrictErrorHandler());

        return fhirContext;
    }
}