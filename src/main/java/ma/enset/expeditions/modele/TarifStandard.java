package ma.enset.expeditions.modele;

import java.math.BigDecimal;

public class TarifStandard implements PolitiqueTarifaire {
    @Override
    public BigDecimal cout(BigDecimal poidsKg, BigDecimal distanceKm) {
        return new BigDecimal("5").add(new BigDecimal("0.08").multiply(distanceKm))
                .add(new BigDecimal("1.50").multiply(poidsKg));
    }
}
