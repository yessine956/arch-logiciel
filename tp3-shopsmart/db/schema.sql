-- TP3 ShopSmart — schéma de la base utilisée par GestionnaireCommandeShopSmart
--
-- Une seule table, volontairement simple (un produit par commande) : le
-- TP porte sur le refactoring du CODE, pas sur la modélisation
-- relationnelle. On reste cohérent avec le reste du chapitre.

CREATE DATABASE IF NOT EXISTS shopsmart_tp CHARACTER SET utf8mb4;
USE shopsmart_tp;

DROP TABLE IF EXISTS commandes;

CREATE TABLE commandes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    client          VARCHAR(100)   NOT NULL,
    produit         VARCHAR(100)   NOT NULL,
    categorie       VARCHAR(20)    NOT NULL,   -- ELECTRONIQUE | VETEMENT | ALIMENTAIRE
    quantite        INT            NOT NULL,
    prix_unitaire   DECIMAL(10,2)  NOT NULL,
    mode_paiement   VARCHAR(20)    NOT NULL,   -- CB | PAYPAL | VIREMENT
    total_ht        DECIMAL(10,2)  NOT NULL,
    total_ttc       DECIMAL(10,2)  NOT NULL,
    date_commande   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Utilisateur applicatif dédié (ne pas utiliser root depuis le code Java).
-- Adaptez le mot de passe si besoin ; il doit ensuite être identique dans
-- GestionnaireCommandeShopSmart (constante URL/USER/PASSWORD en haut du
-- fichier, un seul endroit à changer).
CREATE USER IF NOT EXISTS 'shopsmart'@'localhost' IDENTIFIED WITH mysql_native_password BY 'shopsmart_pwd';
GRANT ALL PRIVILEGES ON shopsmart_tp.* TO 'shopsmart'@'localhost';
FLUSH PRIVILEGES;
