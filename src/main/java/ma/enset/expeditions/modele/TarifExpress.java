package ma.enset.expeditions.modele;

import java.math.BigDecimal;

public class TarifExpress implements PolitiqueTarifaire {
    @Override
    public BigDecimal cout(BigDecimal poidsKg, BigDecimal distanceKm) {
        return new BigDecimal("10").add(new BigDecimal("0.12").multiply(distanceKm))
                .add(new BigDecimal("2").multiply(poidsKg));
    }
}
