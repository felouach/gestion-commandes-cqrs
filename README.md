# gestion-commandes-cqrs

Application distribuée de gestion des clients, des produits et des commandes avec Java, Spring Cloud, Axon, Kafka Streams et React.

- [Architecture technique et diagramme de classes](docs/architecture.md)
- [Rapport de réalisation](docs/rapport.md)

## Démarrage

Prérequis : Java 17 ou plus récent, Maven et Docker Compose.

Copier `.env.example` vers `.env` et renseigner les six variables. Les trois mots de passe des comptes MySQL applicatifs acceptent les lettres, les chiffres, le tiret et le souligné. La configuration locale reste dans le fichier ignoré par Git.

```sh
mvn package
docker compose up --build -d
docker compose ps
```

Ouvrir la console Keycloak sur [localhost:8089](http://localhost:8089/admin/), se connecter avec le compte d’administration défini dans `.env`, sélectionner le domaine `commandes` et créer un utilisateur. Attribuer un mot de passe dans **Credentials**. Ouvrir ensuite le [frontend](http://localhost:5173) et se connecter avec cet utilisateur.

## Démonstration

1. Créer un client dans l’onglet **Clients**.
2. Dans **Catalogue**, créer une catégorie et un produit disponible à 150 MAD, avec au moins deux unités en stock.
3. Dans **Commandes**, choisir le client et le produit, commander deux unités et appliquer une remise de 10 %. La commande apparaît avec un total de 270 MAD.
4. Activer la commande, puis vérifier la mise à jour de son statut.
5. Dans **Statistiques**, vérifier la fenêtre de cinq secondes qui contient l’enregistrement de la commande.

Le script [smoke.ps1](scripts/smoke.ps1) automatise le parcours métier. Pour la pile Docker, définir `COMMANDES_ACCESS_TOKEN` avec un jeton d’accès issu de la connexion au frontend, puis exécuter depuis la racine :

```powershell
./scripts/smoke.ps1 -Gateway http://localhost:8080
```

`docker compose down` arrête la pile et conserve les données dans les volumes nommés.
