package ma.enset.expeditions.modele;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Expedition {
    private static final System.Logger JOURNAL = System.getLogger(Expedition.class.getName());

    private final Colis colis;
    private final Set<ObservateurExpedition> observateurs = new LinkedHashSet<>();
    private Itineraire itineraire;
    private EtatExpedition etat = EtatExpedition.PREPARATION;

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis est obligatoire");
    }

    public void definirItineraire(Itineraire itineraire) {
        etat.verifierModificationItineraire();
        this.itineraire = Objects.requireNonNull(itineraire, "L’itinéraire est obligatoire");
    }

    public BigDecimal estimerCout() {
        return itineraireRequis().troncons().stream().map(troncon -> troncon.coutPour(colis))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public EtatExpedition etat() {
        return etat;
    }

    public void expedier() {
        EtatExpedition nouvelEtat = etat.expedier();
        itineraireRequis();
        changerEtat(nouvelEtat);
    }

    public void confirmerLivraison() {
        changerEtat(etat.confirmerLivraison());
    }

    public void abonner(ObservateurExpedition observateur) {
        observateurs.add(Objects.requireNonNull(observateur, "L’observateur est obligatoire"));
    }

    public void desabonner(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private Itineraire itineraireRequis() {
        if (itineraire == null) {
            throw new IllegalStateException("L’expédition ne possède pas encore d’itinéraire");
        }
        return itineraire;
    }

    private void changerEtat(EtatExpedition nouvelEtat) {
        EtatExpedition ancienEtat = etat;
        etat = nouvelEtat;
        for (ObservateurExpedition observateur : List.copyOf(observateurs)) {
            try {
                observateur.etatChange(ancienEtat, nouvelEtat);
            } catch (RuntimeException e) {
                JOURNAL.log(System.Logger.Level.WARNING, "Une notification d’expédition a échoué", e);
            }
        }
    }
}
