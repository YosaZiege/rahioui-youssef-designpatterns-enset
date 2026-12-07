package ma.enset.expeditions.modele;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ColisTest {
    @Test
    void conserveLePoidsFractionnairePourLeCalculDuTarif() {
        var poids = new BigDecimal("1.2345");
        assertEquals(poids, new Colis("C-01", poids).poidsKg());
    }

    @Test
    void refuseLesPoidsNulsOuNegatifs() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-01", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C-01", new BigDecimal("-0.1")));
    }
}
