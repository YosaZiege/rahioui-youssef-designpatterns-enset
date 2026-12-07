package ma.enset.expeditions.modele;

import java.util.List;

public record Itineraire(List<Troncon> troncons) {
    public Itineraire {
        troncons = List.copyOf(troncons);
        if (troncons.isEmpty()) {
            throw new IllegalArgumentException("Un itinéraire doit contenir au moins un tronçon");
        }
        for (int i = 1; i < troncons.size(); i++) {
            if (!troncons.get(i - 1).arrivee().code().equals(troncons.get(i).depart().code())) {
                throw new IllegalArgumentException("Les tronçons de l’itinéraire doivent se suivre");
            }
        }
    }
}
