package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.util.Objects;

public record SuiviRenforce(PolitiqueTarifaire tarif) implements PolitiqueTarifaire {
    public SuiviRenforce {
        Objects.requireNonNull(tarif, "Le tarif à décorer est obligatoire");
    }

    @Override
    public BigDecimal cout(BigDecimal poidsKg, BigDecimal distanceKm) {
        return tarif.cout(poidsKg, distanceKm).add(BigDecimal.valueOf(3));
    }
}
