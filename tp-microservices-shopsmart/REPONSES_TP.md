# ShopSmart — Réponses aux questions de l'énoncé

Ces réponses expliquent les choix techniques et les résultats attendus. Les résultats observés et les captures doivent être ajoutés après les tests locaux.

## Étape 0
**0.1.** Une base par service rend chaque service propriétaire de ses données. Il peut faire évoluer son schéma, se déployer et être dimensionné indépendamment. Les échanges se font par des contrats HTTP et non par accès direct aux tables d'un autre service.

## Étape 1
**1.1.** Les produits et commandes appartiennent à deux bases distinctes. Une clé étrangère interservices couplerait leurs schémas. On perd le contrôle référentiel automatique entre les bases ; order-service vérifie le produit via la réservation HTTP de product-service. La réservation confirme l'existence au moment de l'appel.

**1.2.** Une jointure SQL par root est techniquement possible sur le même serveur mais elle viole l'autonomie des services et suppose que les deux bases restent sur ce serveur. Les comptes dédiés empêchent l'accès croisé.

## Étape 2
**2.1.** La règle métier réside dans ProduitService.reserver : quantité positive, produit existant, stock suffisant. Un verrou de ligne et une transaction réduisent le risque de réservations concurrentes incohérentes. Le CHECK SQL constitue une protection supplémentaire ; le contrôle métier permet de répondre 400, 404 ou 409.

**2.2.** ddl-auto=none conserve les tables et les données initialisées par le script SQL. create-drop demanderait à Hibernate de recréer le schéma au démarrage et de le supprimer à l'arrêt, ce qui pourrait faire perdre les données.

## Étape 3
**3.1.** Commande stocke produitId pour ne pas dépendre de l'entité, du repository ou de la base Catalogue. Pour afficher le nom, appeler GET /api/produits/{id} ou conserver un instantané métier si nécessaire. Le prix unitaire est enregistré au moment de la commande.

**3.2.** Les DTO sont des contrats d'échange légers, recopiés côté client ; partager obligatoirement une bibliothèque Java commune pourrait imposer des mises à jour synchronisées. Les deux services doivent néanmoins respecter le même format JSON.

## Étape 4
**4.1.** L'API Gateway fournit une adresse unique et masque les adresses internes. Les routes fixes ne découvrent ni ne répartissent automatiquement le trafic entre plusieurs instances. Un mécanisme de découverte et de répartition de charge serait nécessaire.

## Étape 5
**5.1.** La réservation est validée dans la transaction locale de product-service avant que order-service n'insère la commande. Si l'insertion échoue, la transaction locale de réservation reste validée. Dans le monolithe, une transaction unique peut annuler les deux écritures.

**5.2.** On peut utiliser une compensation (libérer la réservation si la commande échoue) orchestrée par une saga, ou une réservation temporaire avec expiration et confirmation. Les événements et les opérations idempotentes aident à fiabiliser la coordination.

**5.3.** Sans timeout de connexion ou de lecture, une demande pourrait rester bloquée longtemps pendant une panne ; cela occuperait des ressources et dégraderait le service. Ici les délais sont de 1 s et 2 s respectivement.

### Tests à faire réellement
1. Arrêter uniquement product-service (Ctrl+C). POST /api/commandes via la gateway : attendu 503 ; GET /api/commandes : attendu 200. Mesurer le délai. Relancer le catalogue.
2. Dans MySQL, noter le stock du produit 1 avant toute manipulation.
   `SELECT stock FROM shopsmart_catalogue.produit WHERE id=1;`
3. Dans les bases de démonstration uniquement, renommer la table :
   `RENAME TABLE shopsmart_commandes.commandes TO shopsmart_commandes.commandes_tmp;`
4. POST /api/commandes avec {"produitId":1,"quantite":3} : 500 attendu. Vérifier le stock et l'absence de la nouvelle commande dans commandes_tmp.
5. Réparer la table même si le test n'a pas réussi :
   `RENAME TABLE shopsmart_commandes.commandes_tmp TO shopsmart_commandes.commandes;`
6. Rétablir le stock du produit 1 à la valeur notée à l'étape 2, uniquement après vérification de la diminution voulue et sur la base de test. Dans un système réel, une correction manuelle sans coordination pourrait écraser des modifications concurrentes.

## Étape 6 — Bilan

| Critère | Monolithe | Deux services |
|---|---|---|
| Nom du produit d'une commande | Jointure ou association locale | Appel HTTP au catalogue ou instantané |
| Commande et stock | Une transaction ACID possible | Transactions locales indépendantes |
| Panne du catalogue | Peut affecter l'application entière | Créations bloquées, consultation des commandes possible |
| Évolution du schéma produit | Risque de toucher les autres couches du même système | Libre côté catalogue si contrat API conservé |
| Dimensionnement du catalogue | Dimensionner l'ensemble | Déployer davantage d'instances du catalogue |

**6.2.** Base par service : shopsmart_catalogue et shopsmart_commandes ; contrat : les DTO JSON ; couplage faible : order-service appelle l'API sans accéder aux tables Catalogue ; passerelle : routes du gateway ; panne isolée : lecture des commandes possible lorsque le catalogue est arrêté.

**6.1.** Pour trois développeurs sans pics de trafic, un monolithe modulaire est souvent préférable : une application structurée en modules, moins de complexité opérationnelle et transactions simples. L'extraction en services devient pertinente si des besoins d'autonomie, de déploiement ou de montée en charge le justifient.
