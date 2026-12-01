# Architecture technique

Les services clients, catalogue et commandes séparent les opérations d’écriture des consultations. Les agrégats Axon valident les commandes et enregistrent les événements dans Axon Server. Des processeurs indépendants consomment ces événements et maintiennent des projections MySQL propres à chaque domaine.

```mermaid
flowchart LR
    UI[Frontend] --> GW[Gateway]
    GW --> W[Services de commande]
    GW --> Q[Services de consultation]
    W --> AX[Axon Server]
    AX --> Q
    Q --> DB[(Projections MySQL)]
    AX --> P[Publication des événements de commande]
    P --> K[Kafka]
    K --> S[Kafka Streams]
    S --> R[Statistiques des commandes]
    UI --> I[Service d’identité]
    GW -. découverte .-> E[Eureka]
    W -. configuration .-> C[Config Service]
    Q -. configuration .-> C
```

Une réponse à une requête d’écriture confirme que l’événement a été enregistré. La consultation peut refléter cette écriture avec un délai, selon l’avancement du processeur de projection.

Le montant d’une commande est calculé sur ses lignes avec le prix unitaire enregistré à la création. La remise est un pourcentage compris entre 0 et 100. Les statistiques comptent les créations de commandes par fenêtre fixe de cinq secondes, d’après la date de l’événement.

## Applications déployées

| Application métier | Écriture | Consultation | Projection MySQL |
| --- | --- | --- | --- |
| Clients | `customer-command` (8081) | `customer-query` (8082) | `customers` |
| Catalogue | `inventory-command` (8083) | `inventory-query` (8084) | `inventory` |
| Commandes | `order-command` (8085) | `order-query` (8086) | `orders` |

Avant d’enregistrer un produit, le service de commande du catalogue vérifie la catégorie dans son modèle de lecture. Lors de la création d’une commande, le service de commande consulte les modèles de lecture des clients et du catalogue pour valider les références, l’état du produit et les quantités demandées.

## Modèle métier

```mermaid
classDiagram
    class Client {
        UUID id
        String nom
        String adresse
        String email
        String telephone
    }
    class Categorie {
        UUID id
        String nom
        String description
    }
    class Produit {
        UUID id
        String nom
        BigDecimal prix
        int quantiteStock
        EtatProduit etat
    }
    class Commande {
        UUID id
        Instant dateCommande
        LocalDate dateLivraison
        String adresseLivraison
        StatutCommande statut
    }
    class LigneCommande {
        UUID id
        int quantite
        BigDecimal prixUnitaire
        BigDecimal remise
    }
    class EtatProduit {
        <<enumeration>>
        AVAILABLE
        OUT_OF_STOCK
        IN_PRODUCTION
        DISCONTINUED
    }
    class StatutCommande {
        <<enumeration>>
        CREATED
        ACTIVATED
        ABANDONED
        PREPARING
        SHIPPED
        DELIVERED
    }
    Categorie "1" <-- "*" Produit
    Client "1" <-- "*" Commande
    Commande "1" *-- "1..*" LigneCommande
    Produit "1" <-- "*" LigneCommande
```

Les relations entre domaines sont des références par identifiant. Les bases de lecture restent propres à leurs services.
