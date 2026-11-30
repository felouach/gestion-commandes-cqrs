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
    Categorie "1" <-- "*" Produit
    Client "1" <-- "*" Commande
    Commande "1" *-- "1..*" LigneCommande
    Produit "1" <-- "*" LigneCommande
```

Les relations entre domaines sont des références par identifiant. Les bases de lecture restent propres à leurs services.
