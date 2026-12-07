# Q5 — Améliorations proposées

| Pattern | Application au projet |
|---|---|
| **Builder** | `ItineraireBuilder` permettrait de saisir les tronçons un par un depuis JavaFX et de signaler dès la saisie qu’un départ ne correspond pas à l’arrivée précédente. `build()` appellerait le constructeur d’`Itineraire` pour conserver la validation et obtenir une liste immuable. Le remplacement passerait toujours par `Expedition.definirItineraire(...)`, donc resterait réservé à l’état `PREPARATION`. |
| **Fabrique simple** | `FabriqueTarifs` transformerait le choix de l’interface (« Standard », « Express » ou « Ancien ») en `PolitiqueTarifaire`. Elle assemblerait ensuite les décorateurs choisis. Le contrôleur ne dépendrait ainsi ni des constructeurs concrets ni de l’ancien calculateur. |

# Q6 — Interface JavaFX

```bash
mvn -B -ntp javafx:run
```

La fenêtre `expedition.fxml` affiche le colis, l’itinéraire, le tarif et l’état. Le trajet de démonstration coûte **44,60 DH** pour un colis de 2 kg. En préparation, on peut modifier le colis, ajouter ou remplacer un tronçon et choisir ses options.

Pour la démonstration, cliquer sur **Expédier** avec le rôle `CLIENT` : le refus s’affiche et l’état reste « En préparation ». Passer au rôle `AGENT` pour expédier puis confirmer la livraison. L’observateur met à jour l’état et verrouille l’édition après le départ.

[Maquette initiale](maquette-javafx.svg)
