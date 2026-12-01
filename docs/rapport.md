# Rapport de réalisation

## Objectif

L’application gère des clients, un catalogue de produits et des commandes. Le [document d’architecture](architecture.md) présente la topologie et le diagramme de classes global.

## Parcours métier

Le service clients enregistre les coordonnées. Le service catalogue enregistre les catégories et les produits avec le prix, le stock et l’état. Les commandes référencent ces ressources par identifiant. Le prix du produit est récupéré au moment de la commande et enregistré avec chaque ligne. Chaque montant est arrondi à deux décimales par ligne, puis les lignes sont additionnées. Une commande créée suit les transitions d’état validées par son agrégat.

Le service vérifie la disponibilité et la quantité en stock à partir du modèle de lecture du catalogue. La réservation et la décrémentation du stock relèveraient d’un processus métier supplémentaire avec des événements de réservation et de compensation.

## Écriture, lecture et statistiques

Chaque service métier déploie indépendamment une application d’écriture et une application de lecture. Axon Server conserve l’historique des événements. Les applications de lecture consomment cet historique avec leurs propres processeurs et matérialisent les vues dans MySQL. Un client peut recevoir une réponse HTTP 201 avant que la projection soit prête et retrouver la ressource après la mise à jour de sa vue.

Le processeur de publication Kafka utilise l’identifiant de commande et l’horodatage de création. L’agrégation déduplique les identifiants, puis calcule un nombre et un total par fenêtre fixe de cinq secondes. Un événement peut rejoindre une fenêtre jusqu’à cinq secondes après sa fermeture selon la progression du temps du flux. L’API expose les fenêtres non vides des cinq dernières minutes.

## Services techniques et accès

Gateway route les écritures et les lectures vers les applications enregistrées dans Eureka. Le Config Service charge les réglages communs dans le dépôt de configuration. Keycloak authentifie l’utilisateur et délivre un jeton avec l’audience `commandes-api`. Gateway vérifie la signature, l’émetteur, l’audience et la validité du jeton. Le frontend utilise le flux authorization code avec PKCE.

Docker Compose installe les composants sur un réseau privé. Le frontend, Keycloak et Gateway sont accessibles depuis la machine hôte. Les applications métier, les bases et les brokers sont accessibles à l’intérieur du réseau.

## Vérification

Le script de démonstration crée un client, une catégorie, un produit et une commande de deux unités à 150 MAD avec une remise de 10 %. Il vérifie que la projection contient la commande de 270 MAD, puis que le passage au statut activé se répercute dans la vue. Le [guide de démarrage](../README.md) indique comment exécuter ce parcours.

### Résultats vérifiés

- Maven a validé le calcul d’une commande avec remise, la reconstruction du statut depuis l’historique et le refus d’une transition invalide.
- Le test Kafka Streams a validé le calcul sur deux fenêtres consécutives et le traitement d’un doublon.
- Sur la pile Docker, Gateway a refusé un appel anonyme avec HTTP 401. Le même parcours, avec un jeton Keycloak valide, a créé et lu une commande de 270 MAD, puis vérifié son activation. La fenêtre Kafka Streams a affiché une commande pour 270 MAD.
- Dans le navigateur, la connexion Keycloak a ouvert le tableau React avec les commandes activées et leurs montants. La navigation vers les statistiques et la déconnexion ont également été vérifiées.
