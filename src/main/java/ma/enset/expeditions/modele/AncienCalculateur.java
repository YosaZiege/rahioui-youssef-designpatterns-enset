package ma.enset.expeditions.modele;

@FunctionalInterface
public interface AncienCalculateur {
    int prixCentimes(int poidsGrammes, double distanceKm);
}
