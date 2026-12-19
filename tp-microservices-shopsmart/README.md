# ShopSmart — TP Microservices

Version complétée à partir du starter fourni : trois applications Spring Boot 3.5.6 / Java 17, deux bases MySQL et une passerelle Spring Cloud 2025.0.0.

| Service | Port | Base |
|---|---:|---|
| product-service | 8081 | shopsmart_catalogue |
| order-service | 8082 | shopsmart_commandes |
| gateway-service | 8080 | aucune |

## Démarrage rapide (Windows)

1. Arrêter les anciennes instances Tomcat et autres applications sur 8080, 8081 et 8082 lorsque nécessaire. Garder MySQL (Laragon) démarré sur 3306.
2. **Attention :** le script fourni `shopsmart-mysql.sql` supprime et recrée les deux bases de ShopSmart et leurs comptes. Ne l'exécuter que pour une première initialisation de test ou après sauvegarde des données ShopSmart. Il ne modifie pas unishop_db. Depuis le dossier racine ShopSmart, ouvrir cmd puis exécuter `mysql -u root < shopsmart-mysql.sql` si votre compte root local n'a pas de mot de passe (sinon ajouter `-p`). Ou utiliser MySQL Workbench.
3. Lancer les services dans trois terminaux (depuis la racine) :
   - `cd product-service` puis `mvnw.cmd spring-boot:run` ; attendre le démarrage.
   - `cd order-service` puis `mvnw.cmd spring-boot:run` ; attendre le démarrage.
   - `cd gateway-service` puis `mvnw.cmd spring-boot:run` ; attendre le démarrage.
   Le fichier `demarrer-services.cmd` permet aussi de préparer les trois consoles en parallèle. Ne tester qu'une fois tous les démarrages terminés.
4. Dans le navigateur, ouvrir `http://localhost:8080/api/produits`. Lancer `tester.cmd` pour les principales requêtes, ou utiliser `tests.http` pour le scénario complet. Les commandes et réservations modifient réellement le stock de la base de test.
5. Capturer les démarrages, les résultats HTTP et les requêtes SQL. Effectuer les exercices de panne et de cohérence décrits dans l'énoncé (étape 5), puis rétablir la base.

## Notes
- Les comptes et mots de passe MySQL sont ceux de démonstration fournis dans le TP ; usage local uniquement.
- La réservation utilise une transaction locale et un verrou pessimiste. Une panne après la réservation et avant l'insertion de la commande peut laisser un stock diminué : c'est précisément l'expérience demandée à l'étape 5 ; aucune atomicité interservices n'est prétendue.
- La validation fonctionnelle doit être faite avec vos propres instances et résultats, non avec des captures simulées.
