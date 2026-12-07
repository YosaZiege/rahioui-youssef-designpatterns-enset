# Q2. Diagramme de classes des expéditions

```mermaid
---
config:
  themeVariables:
    clusterBkg: '#f5f8fb'
    clusterBorder: '#7b94aa'
  themeCSS: |
    .cluster-label text { font-weight: 700; }
  state:
    nodeSpacing: 22
    rankSpacing: 105
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB
    namespace Metier["Modèle métier"] {
      class Expedition {
        +definirItineraire(Itineraire)
        +estimerCout() BigDecimal
        +etat() EtatExpedition
        +expedier()
        +confirmerLivraison()
        +abonner(ObservateurExpedition)
        +desabonner(ObservateurExpedition)
      }
      class Colis {
        String reference
        BigDecimal poidsKg
      }
      class Itineraire {
        List~Troncon~ troncons
      }
      class Troncon {
        BigDecimal distanceKm
        +avecTarif(PolitiqueTarifaire) Troncon
        +coutPour(Colis) BigDecimal
      }
      class Site {
        String code
        String nom
        TypeSite type
      }
      class TypeSite {
        <<enumeration>>
        DEPOT
        CENTRE_DE_TRI
        POINT_RELAIS
      }
    }
    namespace Cycle["Cycle de vie : State et Observer"] {
      class EtatExpedition {
        <<enumeration>>
        PREPARATION
        EN_TRANSIT
        LIVREE
      }
      class ObservateurExpedition {
        <<interface>>
        +etatChange(EtatExpedition, EtatExpedition)
      }
    }
    namespace Aspects["Aspects : AspectJ"] {
      class ControleAcces {
        <<aspect>>
        operationSensible()
      }
      class Journalisation {
        <<aspect>>
        methodeDuModele()
      }
      class ContexteRole {
        +aRole(Role) boolean
        +executerAvec(Role, Runnable)
      }
      class Role {
        <<enumeration>>
        AGENT
        CLIENT
      }
    }
    namespace Tarification["Tarification : Strategy et Adapter"] {
      class PolitiqueTarifaire {
        <<interface>>
        +cout(BigDecimal, BigDecimal) BigDecimal
      }
      class AncienCalculateur {
        <<interface>>
        +prixCentimes(int, double) int
      }
      class TarifStandard
      class TarifExpress
      class AdaptateurTarifAncien
    }
    namespace Options["Options : Decorator"] {
      class SuiviRenforce
      class ManutentionSpeciale
    }
    Expedition --> "1" Colis
    Expedition --> "0..1" Itineraire
    Expedition --> "1" EtatExpedition : état courant
    Expedition --> "0..*" ObservateurExpedition : abonnés
    ControleAcces ..> Expedition : avant expédition et livraison
    ControleAcces ..> ContexteRole : exige AGENT
    ContexteRole --> Role
    Journalisation ..> Expedition : succès ou exception
    Itineraire --> "1..*" Troncon : ordre de parcours
    Troncon --> "1" Site : départ
    Troncon --> "1" Site : arrivée
    Site --> TypeSite
    Troncon --> "1" PolitiqueTarifaire : stratégie
    PolitiqueTarifaire <|.. TarifStandard
    PolitiqueTarifaire <|.. TarifExpress
    PolitiqueTarifaire <|.. AdaptateurTarifAncien
    AdaptateurTarifAncien --> "1" AncienCalculateur
    PolitiqueTarifaire <|.. SuiviRenforce
    PolitiqueTarifaire <|.. ManutentionSpeciale
    SuiviRenforce --> "1" PolitiqueTarifaire : délégué
    ManutentionSpeciale --> "1" PolitiqueTarifaire : délégué
```

- **Strategy :** un tronçon délègue son tarif à `PolitiqueTarifaire`. `avecTarif` retourne un tronçon avec la nouvelle stratégie ; l’itinéraire est remplacé avec `definirItineraire`.
- **Adapter :** `AdaptateurTarifAncien` arrondit le poids au gramme et convertit les centimes retournés en DH.
- **Decorator :** `SuiviRenforce` et `ManutentionSpeciale` enveloppent une politique existante. Les envelopper l’un dans l’autre ajoute 3 DH et 7 DH au même tronçon.
- **State :** chaque valeur d’`EtatExpedition` définit ses opérations autorisées. Seule `PREPARATION` permet de remplacer l’itinéraire.
- **Observer :** `Expedition` notifie les abonnés après une transition réussie. Un refus laisse l’état inchangé et ne déclenche aucune notification.
- **AspectJ :** `ControleAcces` vérifie le rôle `AGENT` avant `expedier()` et `confirmerLivraison()`. `Journalisation` enregistre le nom et l’issue des méthodes du paquet `modele`, y compris les méthodes privées et les refus d’accès. `ContexteRole` fournit le rôle pour les tests et la démonstration.

Une expédition peut être créée sans itinéraire. Dès qu’un itinéraire est défini, il comporte au moins un tronçon et les codes des sites adjacents coïncident.

## Cycle d’une expédition

```mermaid
stateDiagram-v2
    direction LR
    state "Préparation" as Preparation
    state "En transit" as Transit
    state "Livrée" as Livree
    [*] --> Preparation
    Preparation --> Transit : expedier() avec itinéraire valide et rôle AGENT
    Transit --> Livree : confirmerLivraison() avec rôle AGENT
```
