package br.com.fiap.laudoapi.converter;

import br.com.fiap.laudoapi.config.AbstractTest;
import br.com.fiap.laudoapi.infra.adapter.database.converter.CnsCriptografadoConverter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Base64;

@SpringBootTest
class CnsCriptografadoConverterTest extends AbstractTest {

    @Autowired
    private CnsCriptografadoConverter cnsCriptografadoConverter;

    @Test
    void convertToDatabaseColumnTest() {
        var cifrado = Assertions.assertDoesNotThrow(() -> cnsCriptografadoConverter.convertToDatabaseColumn("700000000000003"));

        Assertions.assertFalse(cifrado.contains("700000000000003"));
        Assertions.assertNotEquals(cifrado, cnsCriptografadoConverter.convertToDatabaseColumn("700000000000003"));
        Assertions.assertNull(cnsCriptografadoConverter.convertToDatabaseColumn(null));
    }

    @Test
    void convertToEntityAttributeTest() {
        var cifrado = cnsCriptografadoConverter.convertToDatabaseColumn("700000000000003");

        var cns = Assertions.assertDoesNotThrow(() -> cnsCriptografadoConverter.convertToEntityAttribute(cifrado));
        Assertions.assertEquals("700000000000003", cns);
    }

    @Test
    void convertToEntityAttributeComChaveErradaTest() {
        var cifrado = cnsCriptografadoConverter.convertToDatabaseColumn("700000000000003");
        var converterComOutraChave = new CnsCriptografadoConverter("tiCqO+nhbm7RwV2IaHN4NF+Gp3NInq7imjmAxrcrNpA=");

        Assertions.assertThrows(IllegalStateException.class, () -> converterComOutraChave.convertToEntityAttribute(cifrado));
    }

    @Test
    void convertToEntityAttributeComTextoAdulteradoTest() {
        var bytes = Base64.getDecoder().decode(cnsCriptografadoConverter.convertToDatabaseColumn("700000000000003"));
        bytes[bytes.length - 1] ^= 1;
        var adulterado = Base64.getEncoder().encodeToString(bytes);

        Assertions.assertThrows(IllegalStateException.class, () -> cnsCriptografadoConverter.convertToEntityAttribute(adulterado));
        Assertions.assertThrows(IllegalStateException.class, () -> cnsCriptografadoConverter.convertToEntityAttribute("700000000000003"));
    }

    @Test
    void chaveInvalidaTest() {
        Assertions.assertThrows(IllegalStateException.class, () -> new CnsCriptografadoConverter(""));
        Assertions.assertThrows(IllegalStateException.class, () -> new CnsCriptografadoConverter("YWJj"));
    }
}