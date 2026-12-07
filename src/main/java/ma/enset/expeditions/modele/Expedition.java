package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.util.Objects;

public class Expedition {
    private final Colis colis;
    private Itineraire itineraire;

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis est obligatoire");
    }

    public void definirItineraire(Itineraire itineraire) {
        this.itineraire = Objects.requireNonNull(itineraire, "L’itinéraire est obligatoire");
    }

    public BigDecimal estimerCout() {
        if (itineraire == null) {
            throw new IllegalStateException("L’expédition ne possède pas encore d’itinéraire");
        }
        return itineraire.troncons().stream().map(troncon -> troncon.coutPour(colis))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
