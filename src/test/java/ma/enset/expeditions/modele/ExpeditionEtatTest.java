package ma.enset.expeditions.modele;

import static ma.enset.expeditions.modele.EtatExpedition.EN_TRANSIT;
import static ma.enset.expeditions.modele.EtatExpedition.LIVREE;
import static ma.enset.expeditions.modele.EtatExpedition.PREPARATION;
import static ma.enset.expeditions.securite.ContexteRole.executerAvec;
import static ma.enset.expeditions.securite.Role.AGENT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExpeditionEtatTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
    private final Expedition expedition = new Expedition(new Colis("C-03", new BigDecimal("2")));

    @Test
    void notifieDeuxAbonnesApresChaqueTransitionEtRespecteLeDesabonnement() {
        List<String> tableauDeBord = new ArrayList<>();
        List<EtatExpedition> informationClient = new ArrayList<>();
        ObservateurExpedition client = (avant, apres) -> informationClient.add(apres);
        expedition.abonner((avant, apres) -> {
            assertEquals(apres, expedition.etat());
            tableauDeBord.add(avant + " -> " + apres);
        });
        expedition.abonner(client);

        assertEquals(PREPARATION, expedition.etat());
        expedition.definirItineraire(itineraire("90"));
        executerAvec(AGENT, expedition::expedier);
        assertEquals(EN_TRANSIT, expedition.etat());
        expedition.desabonner(client);
        executerAvec(AGENT, expedition::confirmerLivraison);

        assertEquals(LIVREE, expedition.etat());
        assertEquals(List.of("PREPARATION -> EN_TRANSIT", "EN_TRANSIT -> LIVREE"), tableauDeBord);
        assertEquals(List.of(EN_TRANSIT), informationClient);
    }

    @Test
    void refuseExpeditionSansItineraireEtLivraisonAvantDepart() {
        List<EtatExpedition> notifications = new ArrayList<>();
        expedition.abonner((avant, apres) -> notifications.add(apres));
        assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::expedier));
        expedition.definirItineraire(itineraire("90"));
        assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::confirmerLivraison));
        assertEquals(PREPARATION, expedition.etat());
        assertTrue(notifications.isEmpty());
    }

    @Test
    void verrouilleItineraireEtRefuseLesTransitionsRepetees() {
        List<EtatExpedition> notifications = new ArrayList<>();
        expedition.abonner((avant, apres) -> notifications.add(apres));
        expedition.definirItineraire(itineraire("90"));
        BigDecimal coutInitial = expedition.estimerCout();
        executerAvec(AGENT, expedition::expedier);
        assertThrows(IllegalStateException.class, () -> expedition.definirItineraire(itineraire("100")));
        assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::expedier));
        assertEquals(EN_TRANSIT, expedition.etat());
        assertEquals(coutInitial, expedition.estimerCout());

        executerAvec(AGENT, expedition::confirmerLivraison);
        assertThrows(IllegalStateException.class, () -> expedition.definirItineraire(itineraire("100")));
        assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::confirmerLivraison));
        assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::expedier));
        assertEquals(LIVREE, expedition.etat());
        assertEquals(List.of(EN_TRANSIT, LIVREE), notifications);
    }

    private Itineraire itineraire(String distance) {
        return new Itineraire(List.of(new Troncon(casa, rabat, new BigDecimal(distance), new TarifStandard())));
    }
}
