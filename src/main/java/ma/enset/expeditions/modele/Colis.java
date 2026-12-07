package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.util.Objects;

public record Colis(String reference, BigDecimal poidsKg) {
    public Colis {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence du colis est obligatoire");
        }
        Objects.requireNonNull(poidsKg, "Le poids est obligatoire");
        if (poidsKg.signum() <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif");
        }
    }
}
