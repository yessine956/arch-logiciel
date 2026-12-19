import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * TP3 — VERSION LEGACY (à refactorer)
 *
 * Contexte : ShopSmart traite une commande de bout en bout — calcul du
 * prix, paiement, sauvegarde en base MySQL, facture, email, log — tout
 * dans une seule méthode. Deux défauts précis à corriger :
 *
 *   1. Le calcul du total (remise fidélité + TVA) est COPIÉ-COLLÉ trois
 *      fois, une fois par catégorie de produit, avec juste quelques
 *      nombres qui changent → redondance (DRY).
 *   2. Le traitement du paiement enchaîne un if/else par mode de
 *      paiement, chacun avec son propre comportement → candidat pour
 *      remplacer le if/else par une interface + polymorphisme.
 *
 * Plus, comme dans les TP précédents : persistance, facture, email et
 * log mélangés dans la même méthode (God Method).
 */
public class GestionnaireCommandeShopSmart {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopsmart_tp";
    private static final String DB_USER = "shopsmart";
    private static final String DB_PASSWORD = "shopsmart_pwd";

    public void traiterCommande(String client, String produit, String categorie,
                                 int quantite, double prixUnitaire, String modePaiement) throws SQLException {

        double totalHT;
        double totalTTC;

        // 1. Calcul du total — dupliqué par catégorie de produit
        if (categorie.equals("ELECTRONIQUE")) {
            totalHT = quantite * prixUnitaire;
            double remise = 0;
            if (quantite >= 3) remise = totalHT * 0.05;
            double apresRemise = totalHT - remise;
            double tva = apresRemise * 0.20;
            totalTTC = apresRemise + tva;

        } else if (categorie.equals("VETEMENT")) {
            totalHT = quantite * prixUnitaire;
            double remise = 0;
            if (quantite >= 2) remise = totalHT * 0.10;
            double apresRemise = totalHT - remise;
            double tva = apresRemise * 0.20;
            totalTTC = apresRemise + tva;

        } else if (categorie.equals("ALIMENTAIRE")) {
            totalHT = quantite * prixUnitaire;
            double remise = 0;
            if (quantite >= 5) remise = totalHT * 0.02;
            double apresRemise = totalHT - remise;
            double tva = apresRemise * 0.055;
            totalTTC = apresRemise + tva;

        } else {
            throw new IllegalArgumentException("Catégorie inconnue : " + categorie);
        }

        // 2. Traitement du paiement — un if/else par mode
        if (modePaiement.equals("CB")) {
            System.out.println("Paiement par carte bancaire : vérification du numéro...");
            System.out.println("Paiement CB validé pour " + totalTTC + " €");

        } else if (modePaiement.equals("PAYPAL")) {
            System.out.println("Paiement par PayPal : redirection vers PayPal...");
            System.out.println("Paiement PayPal validé pour " + totalTTC + " €");

        } else if (modePaiement.equals("VIREMENT")) {
            System.out.println("Paiement par virement : génération des coordonnées bancaires...");
            System.out.println("Virement en attente de confirmation pour " + totalTTC + " €");

        } else {
            throw new IllegalArgumentException("Mode de paiement inconnu : " + modePaiement);
        }

        // 3. Sauvegarde en base MySQL (SQL écrit en dur ici)
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "INSERT INTO commandes (client, produit, categorie, quantite, prix_unitaire, mode_paiement, total_ht, total_ttc) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, client);
            stmt.setString(2, produit);
            stmt.setString(3, categorie);
            stmt.setInt(4, quantite);
            stmt.setDouble(5, prixUnitaire);
            stmt.setString(6, modePaiement);
            stmt.setDouble(7, totalHT);
            stmt.setDouble(8, totalTTC);
            stmt.executeUpdate();
            System.out.println("BDD -> commande enregistrée pour " + client);
        }

        // 4. Facture
        System.out.println("--- FACTURE ---");
        System.out.println("Client : " + client);
        System.out.println("Produit : " + produit + " (" + categorie + ") x" + quantite);
        System.out.println("Total HT : " + totalHT + " €");
        System.out.println("Total TTC : " + totalTTC + " €");

        // 5. Email de confirmation
        System.out.println("EMAIL -> à " + client + " : votre commande de " + produit + " est confirmée (" + totalTTC + " €)");

        // 6. Journal
        System.out.println("LOG -> " + client + " a commandé " + produit + " (" + modePaiement + ") le " + java.time.LocalDate.now());
    }

    public static void main(String[] args) throws SQLException {
        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();
        gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3, 40.0, "CB");
        gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2, 15.0, "PAYPAL");
        gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}
