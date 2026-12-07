package ma.enset.expeditions.vue;

import static ma.enset.expeditions.modele.EtatExpedition.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import ma.enset.expeditions.modele.*;
import ma.enset.expeditions.securite.ContexteRole;
import ma.enset.expeditions.securite.Role;

public class ControleurExpedition {
    @FXML private TextField reference, poids, distance;
    @FXML private ComboBox<Site> depart, arrivee;
    @FXML private ComboBox<String> tarif;
    @FXML private ComboBox<Role> role;
    @FXML private CheckBox suivi, manutention;
    @FXML private Pane editionColis, editionTroncon;
    @FXML private TableView<Troncon> parcours;
    @FXML private TableColumn<Troncon, String> colDepart, colArrivee, colDistance, colTarif;
    @FXML private Button boutonExpedier, boutonLivrer;
    @FXML private Label statut, total, message;

    private Expedition expedition;
    private Colis colis;
    private final NumberFormat nombres = NumberFormat.getNumberInstance(Locale.FRANCE);
    private final ObservateurExpedition observateur = (avant, apres) -> afficherEtat();

    @FXML private void initialize() {
        Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_DE_TRI);
        Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
        depart.getItems().setAll(casa, rabat, kenitra);
        arrivee.getItems().setAll(casa, rabat, kenitra);
        for (ComboBox<Site> choix : List.of(depart, arrivee)) {
            choix.setCellFactory(liste -> celluleSite());
            choix.setButtonCell(celluleSite());
        }
        depart.setValue(rabat);
        arrivee.setValue(kenitra);
        tarif.getItems().setAll("Standard", "Express");
        tarif.setValue("Express");
        role.getItems().setAll(Role.values());
        role.setValue(Role.CLIENT);
        colonne(colDepart, t -> t.depart().nom());
        colonne(colArrivee, t -> t.arrivee().nom());
        colonne(colDistance, t -> nombres.format(t.distanceKm()));
        colonne(colTarif, t -> libelleTarif(t.tarif()));
        nombres.setMinimumFractionDigits(2);

        colis = new Colis("C-01", BigDecimal.valueOf(2));
        expedition = new Expedition(colis);
        expedition.abonner(observateur);
        definirParcours(List.of(new Troncon(casa, rabat, BigDecimal.valueOf(90), new TarifStandard()),
                new Troncon(rabat, kenitra, BigDecimal.valueOf(45),
                        new SuiviRenforce(new ManutentionSpeciale(new TarifExpress())))));
    }

    @FXML private void appliquerColis() {
        agir(() -> {
            Colis nouveau = new Colis(reference.getText().trim(), decimal(poids));
            Expedition preparation = new Expedition(nouveau);
            preparation.definirItineraire(new Itineraire(parcours.getItems()));
            expedition.desabonner(observateur);
            expedition = preparation;
            expedition.abonner(observateur);
            colis = nouveau;
            actualiserTotal();
        });
    }

    @FXML private void ajouterTroncon() { modifierParcours(false); }
    @FXML private void remplacerTroncon() { modifierParcours(true); }

    private void modifierParcours(boolean remplacer) {
        agir(() -> {
            List<Troncon> troncons = new ArrayList<>(parcours.getItems());
            int index = parcours.getSelectionModel().getSelectedIndex();
            if (remplacer && index < 0) throw new IllegalArgumentException("Sélectionnez un tronçon.");
            PolitiqueTarifaire politique = "Express".equals(tarif.getValue()) ? new TarifExpress() : new TarifStandard();
            if (suivi.isSelected()) politique = new SuiviRenforce(politique);
            if (manutention.isSelected()) politique = new ManutentionSpeciale(politique);
            Troncon troncon = new Troncon(depart.getValue(), arrivee.getValue(), decimal(distance), politique);
            if (remplacer) troncons.set(index, troncon);
            else troncons.add(troncon);
            definirParcours(troncons);
        });
    }

    private void definirParcours(List<Troncon> troncons) {
        Itineraire itineraire = new Itineraire(troncons);
        expedition.definirItineraire(itineraire);
        parcours.getItems().setAll(itineraire.troncons());
        afficherEtat();
        actualiserTotal();
    }

    @FXML private void expedier() { agir(() -> ContexteRole.executerAvec(role.getValue(), expedition::expedier)); }
    @FXML private void livrer() { agir(() -> ContexteRole.executerAvec(role.getValue(), expedition::confirmerLivraison)); }
    @FXML private void estimer() { agir(this::actualiserTotal); }

    private void afficherEtat() {
        EtatExpedition etat = expedition.etat();
        statut.setText(switch (etat) {
            case PREPARATION -> "En préparation";
            case EN_TRANSIT -> "En transit";
            case LIVREE -> "Livrée";
        });
        editionColis.setDisable(etat != PREPARATION);
        editionTroncon.setDisable(etat != PREPARATION);
        boutonExpedier.setDisable(etat != PREPARATION);
        boutonLivrer.setDisable(etat != EN_TRANSIT);
    }

    private void actualiserTotal() {
        total.setText(nombres.format(expedition.estimerCout()) + " DH (" + colis.reference() + ")");
    }

    private String libelleTarif(PolitiqueTarifaire tarif) {
        if (tarif instanceof SuiviRenforce option) return libelleTarif(option.tarif()) + " + suivi";
        if (tarif instanceof ManutentionSpeciale option) return libelleTarif(option.tarif()) + " + manutention";
        return tarif instanceof TarifExpress ? "Express" : "Standard";
    }

    private static BigDecimal decimal(TextField champ) {
        return new BigDecimal(champ.getText().trim().replace(',', '.'));
    }

    private static void colonne(TableColumn<Troncon, String> colonne, Function<Troncon, String> valeur) {
        colonne.setCellValueFactory(cellule -> new ReadOnlyStringWrapper(valeur.apply(cellule.getValue())));
        colonne.setSortable(false);
    }

    private static ListCell<Site> celluleSite() {
        return new ListCell<>() {
            @Override protected void updateItem(Site site, boolean vide) {
                super.updateItem(site, vide);
                setText(vide || site == null ? null : site.nom());
            }
        };
    }

    private void agir(Runnable action) {
        message.setText("");
        try {
            action.run();
        } catch (NumberFormatException e) {
            message.setText("Saisissez un nombre valide.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
            message.setText(e.getMessage());
        }
    }

    void fermer() { expedition.desabonner(observateur); }
}
