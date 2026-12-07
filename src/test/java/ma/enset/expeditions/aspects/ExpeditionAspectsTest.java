package ma.enset.expeditions.aspects;

import static ma.enset.expeditions.modele.EtatExpedition.EN_TRANSIT;
import static ma.enset.expeditions.modele.EtatExpedition.LIVREE;
import static ma.enset.expeditions.modele.EtatExpedition.PREPARATION;
import static ma.enset.expeditions.securite.ContexteRole.executerAvec;
import static ma.enset.expeditions.securite.Role.AGENT;
import static ma.enset.expeditions.securite.Role.CLIENT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import ma.enset.expeditions.modele.Colis;
import ma.enset.expeditions.modele.EtatExpedition;
import ma.enset.expeditions.modele.Expedition;
import ma.enset.expeditions.modele.Itineraire;
import ma.enset.expeditions.modele.Site;
import ma.enset.expeditions.modele.TarifStandard;
import ma.enset.expeditions.modele.Troncon;
import ma.enset.expeditions.modele.TypeSite;
import org.junit.jupiter.api.Test;

class ExpeditionAspectsTest {
    @Test
    void refuseSansAgentSansModifierEtatNiNotifier() {
        Expedition expedition = expeditionAvecItineraire();
        List<EtatExpedition> notifications = new ArrayList<>();
        expedition.abonner((avant, apres) -> notifications.add(apres));

        assertThrows(SecurityException.class, () -> executerAvec(CLIENT, expedition::expedier));
        assertEquals(PREPARATION, expedition.etat());
        assertTrue(notifications.isEmpty());
        System.out.println("CLIENT : expédition refusée, état inchangé = " + expedition.etat());

        executerAvec(AGENT, expedition::expedier);
        assertEquals(EN_TRANSIT, expedition.etat());
        assertThrows(SecurityException.class, expedition::confirmerLivraison);
        assertEquals(EN_TRANSIT, expedition.etat());
        assertEquals(List.of(EN_TRANSIT), notifications);
        System.out.println("Sans rôle : livraison refusée, état inchangé = " + expedition.etat());

        executerAvec(AGENT, expedition::confirmerLivraison);
        assertEquals(LIVREE, expedition.etat());
        assertEquals(List.of(EN_TRANSIT, LIVREE), notifications);
    }

    @Test
    void journaliseLesAppelsPrivesLeSuccesEtLesExceptions() {
        Expedition expedition = expeditionAvecItineraire();
        List<String> messages = new ArrayList<>();
        Logger journal = Logger.getLogger("ma.enset.expeditions.journal");
        Handler collecte = new Handler() {
            @Override public void publish(LogRecord record) { messages.add(record.getMessage()); }
            @Override public void flush() {}
            @Override public void close() {}
        };
        journal.addHandler(collecte);
        try {
            assertThrows(SecurityException.class, expedition::expedier);
            assertThrows(IllegalStateException.class, () -> executerAvec(AGENT, expedition::confirmerLivraison));
            executerAvec(AGENT, expedition::expedier);
        } finally {
            journal.removeHandler(collecte);
        }

        assertTrue(messages.contains("Expedition.expedier() : exception SecurityException"), messages::toString);
        assertTrue(messages.contains("Expedition.confirmerLivraison() : exception IllegalStateException"), messages::toString);
        assertTrue(messages.contains("Expedition.expedier() : succès"), messages::toString);
        assertTrue(messages.contains("Expedition.itineraireRequis() : succès"), messages::toString);
    }

    private Expedition expeditionAvecItineraire() {
        Expedition expedition = new Expedition(new Colis("C-04", BigDecimal.valueOf(2)));
        Site depart = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site arrivee = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
        expedition.definirItineraire(new Itineraire(List.of(new Troncon(depart, arrivee, BigDecimal.TEN, new TarifStandard()))));
        return expedition;
    }
}
