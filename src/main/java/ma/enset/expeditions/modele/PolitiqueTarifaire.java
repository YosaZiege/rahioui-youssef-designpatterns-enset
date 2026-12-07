package ma.enset.expeditions.modele;

import java.math.BigDecimal;

@FunctionalInterface
public interface PolitiqueTarifaire {
    BigDecimal cout(BigDecimal poidsKg, BigDecimal distanceKm);
}
