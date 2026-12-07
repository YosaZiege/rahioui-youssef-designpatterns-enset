package ma.enset.expeditions.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExpeditionTarificationTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
    private final Colis colis = new Colis("C-01", new BigDecimal("2"));
    private final Troncon premier = new Troncon(casa, rabat, new BigDecimal("90"), new TarifStandard());
    private final Troncon second = new Troncon(rabat, kenitra, new BigDecimal("45"), new TarifExpress());

    @Test
    void estimeLeCoutDunItineraireAvecDeuxOptionsSurUnSeulTroncon() {
        Expedition expedition = new Expedition(colis);
        expedition.definirItineraire(new Itineraire(List.of(premier, second)));
        assertEquals(new BigDecimal("34.60"), expedition.estimerCout());

        Troncon avecOptions = second.avecTarif(new SuiviRenforce(new ManutentionSpeciale(second.tarif())));
        expedition.definirItineraire(new Itineraire(List.of(premier, avecOptions)));
        assertEquals(new BigDecimal("44.60"), expedition.estimerCout());
    }

    @Test
    void adapteUnCalculateurAncienCommeTarifDeTroncon() {
        AncienCalculateur ancien = (grammes, km) -> {
            assertEquals(1235, grammes);
            assertEquals(90.0, km);
            return 1259;
        };
        Troncon adapte = premier.avecTarif(new AdaptateurTarifAncien(ancien));
        assertEquals(new BigDecimal("12.59"), adapte.coutPour(new Colis("C-02", new BigDecimal("1.2346"))));
    }

    @Test
    void refuseUneDistanceNonPositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new Troncon(casa, rabat, BigDecimal.ZERO, new TarifStandard()));
    }

    @Test
    void refuseUnItineraireVideOuDiscontinu() {
        Troncon retour = new Troncon(casa, kenitra, BigDecimal.TEN, new TarifStandard());
        assertThrows(IllegalArgumentException.class, () -> new Itineraire(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Itineraire(List.of(premier, retour)));
    }

    @Test
    void refuseUneEstimationSansItineraire() {
        Expedition expedition = new Expedition(colis);
        assertThrows(IllegalStateException.class, expedition::estimerCout);
    }

    @Test
    void laListeSourceNePeutPasModifierUnItineraireValide() {
        List<Troncon> troncons = new ArrayList<>(List.of(premier, second));
        Itineraire itineraire = new Itineraire(troncons);
        troncons.clear();
        assertEquals(List.of(premier, second), itineraire.troncons());
    }
}
