import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CommandeRepository {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/shopsmart_tp";
    private static final String DB_USER = "shopsmart";
    private static final String DB_PASSWORD = "shopsmart_pwd";

    private static final String SQL_INSERT =
            "INSERT INTO commandes (client, produit, categorie, quantite, prix_unitaire, mode_paiement, total_ht, total_ttc) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    public void enregistrer(String client, String produit, String categorie, int quantite,
                            double prixUnitaire, String modePaiement, TotalCommande total) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
            stmt.setString(1, client);
            stmt.setString(2, produit);
            stmt.setString(3, categorie);
            stmt.setInt(4, quantite);
            stmt.setDouble(5, prixUnitaire);
            stmt.setString(6, modePaiement);
            stmt.setDouble(7, total.getTotalHT());
            stmt.setDouble(8, total.getTotalTTC());
            stmt.executeUpdate();
        }
        System.out.println("BDD -> commande enregistrée pour " + client);
    }
}