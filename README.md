# gestion-commandes-cqrs

Application distribuée de gestion des clients, des produits et des commandes. Le projet utilise Java 17, Spring Boot, Spring Cloud et Axon.

Le [document d’architecture](docs/architecture.md) décrit les services, les flux d’événements et le modèle métier.

## Démarrage

Copier `.env.example` vers `.env` et renseigner les mots de passe MySQL. Les trois comptes applicatifs acceptent les lettres, les chiffres, le tiret et le souligné.

```sh
mvn package
docker compose up -d
```

Gateway expose l’API sur `http://localhost:8080`. Le [script de démonstration](scripts/smoke.ps1) vérifie la création de la commande et la mise à jour de son statut.

```powershell
./scripts/smoke.ps1 -Gateway http://localhost:8080
```
