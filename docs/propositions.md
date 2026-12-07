# Q5 — Améliorations proposées

| Pattern | Application au projet |
|---|---|
| **Builder** | `ItineraireBuilder` permettrait de saisir les tronçons un par un depuis JavaFX et de signaler dès la saisie qu’un départ ne correspond pas à l’arrivée précédente. `build()` appellerait le constructeur d’`Itineraire` pour conserver la validation et obtenir une liste immuable. Le remplacement passerait toujours par `Expedition.definirItineraire(...)`, donc resterait réservé à l’état `PREPARATION`. |
| **Fabrique simple** | `FabriqueTarifs` transformerait le choix de l’interface (« Standard », « Express » ou « Ancien ») en `PolitiqueTarifaire`. Elle assemblerait ensuite les décorateurs choisis. Le contrôleur ne dépendrait ainsi ni des constructeurs concrets ni de l’ancien calculateur. |

# Q6 — Proposition d’interface JavaFX

![Maquette JavaFX d’une expédition en préparation](maquette-javafx.svg)

Une seule fenêtre suffit : les champs « Référence » et « Poids (kg) » identifient le colis. Une `TableView<Troncon>` affiche les sites, les distances et les tarifs dans l’ordre de parcours. Une `ComboBox` permet de sélectionner le tarif d’un tronçon, et deux `CheckBox` activent les options cumulables. Le bouton **Estimer** appelle `estimerCout()` ; la maquette reprend l’exemple du colis de 2 kg à **44,60 DH**.

Une `Label` affiche l’état. L’interface s’abonne aux changements d’état via `ObservateurExpedition` et se désabonne à la fermeture. Les boutons d’édition sont désactivés après le départ. **Expédier** est disponible en préparation si l’itinéraire est valide ; **Confirmer la livraison** est disponible en transit. Les deux commandes sont réservées aux agents. L’aspect de contrôle reste responsable de l’autorisation, même si un bouton est désactivé dans la fenêtre.

La figure est une maquette de l’interface proposée.
