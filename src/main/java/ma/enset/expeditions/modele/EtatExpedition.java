package ma.enset.expeditions.modele;

public enum EtatExpedition {
    PREPARATION {
        @Override
        void verifierModificationItineraire() {}

        @Override
        EtatExpedition expedier() {
            return EN_TRANSIT;
        }
    },
    EN_TRANSIT {
        @Override
        EtatExpedition confirmerLivraison() {
            return LIVREE;
        }
    },
    LIVREE;

    void verifierModificationItineraire() {
        throw new IllegalStateException("L’itinéraire ne peut être modifié qu’en préparation");
    }

    EtatExpedition expedier() {
        throw new IllegalStateException("Seule une expédition en préparation peut être expédiée");
    }

    EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("Seule une expédition en transit peut être livrée");
    }
}
