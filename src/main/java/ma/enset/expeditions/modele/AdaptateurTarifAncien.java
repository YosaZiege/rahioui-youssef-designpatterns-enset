package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record AdaptateurTarifAncien(AncienCalculateur calculateur) implements PolitiqueTarifaire {
    public AdaptateurTarifAncien {
        Objects.requireNonNull(calculateur, "Le calculateur est obligatoire");
    }

    @Override
    public BigDecimal cout(BigDecimal poidsKg, BigDecimal distanceKm) {
        int poidsGrammes = poidsKg.movePointRight(3).setScale(0, RoundingMode.HALF_UP).intValueExact();
        return BigDecimal.valueOf(calculateur.prixCentimes(poidsGrammes, distanceKm.doubleValue()), 2);
    }
}
