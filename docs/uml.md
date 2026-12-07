# Diagramme de classes — itinéraire et tarification

```mermaid
classDiagram
    class Expedition {
        +definirItineraire(Itineraire itineraire)
        +estimerCout() BigDecimal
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
        +avecTarif(PolitiqueTarifaire tarif) Troncon
        +coutPour(Colis colis) BigDecimal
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
    class PolitiqueTarifaire {
        <<interface>>
        +cout(BigDecimal poidsKg, BigDecimal distanceKm) BigDecimal
    }
    class AncienCalculateur {
        <<interface>>
        +prixCentimes(int poidsGrammes, double distanceKm) int
    }
    Expedition --> "1" Colis
    Expedition --> "0..1" Itineraire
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

Une expédition peut être créée sans itinéraire. Dès qu’un itinéraire est défini, il comporte au moins un tronçon et les codes des sites adjacents coïncident.
