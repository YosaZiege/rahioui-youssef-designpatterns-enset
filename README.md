# Examen Design Patterns : expéditions de colis

Projet Java 17 / Maven. Lancer les tests avec `mvn -B -ntp verify`.

## Plan des six commits

Prendre le premier commit comme point de départ. Espacer les commits de 15 minutes et vérifier le projet avant chaque commit.

| Jalon | Travail | Message de commit |
|---|---|---|
| T+00 | Maven, colis, sites et première validation | `chore: initialiser le projet d’expéditions` |
| T+15 | UML, tronçons, itinéraire, tarifs standard et express, ancien calculateur, options cumulables (Strategy, Adapter, Decorator) | `feat: ajouter la tarification des expéditions` |
| T+30 | Préparation → En transit → Livrée, verrouillage de l’itinéraire et abonnements (State, Observer) | `feat: gérer le cycle de vie des expéditions` |
| T+45 | Aspects de journalisation et contrôle du rôle AGENT ; tests de succès, d’exception et de refus sans changement d’état | `feat: protéger et journaliser le modèle` |
| T+60 | Proposition JavaFX et améliorations justifiées, par exemple un Builder d’itinéraire et une Factory de tarifs | `docs: proposer JavaFX et des améliorations` |
| T+75 | Rapport PDF, diagramme, extraits clés et preuves des tests | `docs: finaliser le rapport d’examen` |

## Captures pour le rapport

- Après le quatrième jalon : résultat de `mvn -B -ntp verify` avec le total des tests. Si ce résultat ne montre pas les traces, ajouter une capture dédiée montrant l’autorisation AGENT, le refus et l’état inchangé.
- Après le cinquième jalon : une capture uniquement si une interface JavaFX tourne. Pour une proposition, un schéma exporté suffit.
- Exporter l’UML en SVG ou PNG plutôt que de prendre une capture de l’éditeur.
