package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.util.Objects;

public record Troncon(Site depart, Site arrivee, BigDecimal distanceKm, PolitiqueTarifaire tarif) {
    public Troncon {
        Objects.requireNonNull(depart, "Le site de départ est obligatoire");
        Objects.requireNonNull(arrivee, "Le site d’arrivée est obligatoire");
        Objects.requireNonNull(tarif, "Le tarif est obligatoire");
        Objects.requireNonNull(distanceKm, "La distance est obligatoire");
        if (distanceKm.signum() <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
    }

    public Troncon avecTarif(PolitiqueTarifaire nouveauTarif) {
        return new Troncon(depart, arrivee, distanceKm, nouveauTarif);
    }

    public BigDecimal coutPour(Colis colis) {
        return tarif.cout(colis.poidsKg(), distanceKm);
    }
}
