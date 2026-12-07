package ma.enset.expeditions.modele;

@FunctionalInterface
public interface ObservateurExpedition {
    void etatChange(EtatExpedition ancienEtat, EtatExpedition nouvelEtat);
}
