import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class GestionnaireCommandeShopSmart {

    private final CalculateurPrix calculateur;
    private final Map<String, ModePaiement> modesPaiement;
    private final CommandeRepository repository;
    private final FactureService facture;
    private final NotificationService notification;
    private final JournalService journal;

    public GestionnaireCommandeShopSmart() {
        this.calculateur = new CalculateurPrix();
        this.modesPaiement = new HashMap<>();
        this.modesPaiement.put("CB", new PaiementCB());
        this.modesPaiement.put("PAYPAL", new PaiementPayPal());
        this.modesPaiement.put("VIREMENT", new PaiementVirement());
        this.repository = new CommandeRepository();
        this.facture = new FactureService();
        this.notification = new NotificationService();
        this.journal = new JournalService();
    }

    public void traiterCommande(String client, String produit, String categorie,
                                int quantite, double prixUnitaire, String modePaiement) throws SQLException {

        TotalCommande total = calculateur.calculerPourCategorie(categorie, quantite, prixUnitaire);

        ModePaiement mode = modesPaiement.get(modePaiement);
        if (mode == null) {
            throw new IllegalArgumentException("Mode de paiement inconnu : " + modePaiement);
        }
        mode.payer(total.getTotalTTC());

        repository.enregistrer(client, produit, categorie, quantite, prixUnitaire, modePaiement, total);
        facture.afficher(client, produit, categorie, quantite, total);
        notification.envoyerConfirmation(client, produit, total.getTotalTTC());
        journal.journaliser(client, produit, modePaiement);
    }

    public static void main(String[] args) throws SQLException {
        GestionnaireCommandeShopSmart gestionnaire = new GestionnaireCommandeShopSmart();
        gestionnaire.traiterCommande("Amina", "Casque Bluetooth", "ELECTRONIQUE", 3, 40.0, "CB");
        gestionnaire.traiterCommande("Karim", "T-shirt ShopSmart", "VETEMENT", 2, 15.0, "PAYPAL");
        gestionnaire.traiterCommande("Sofia", "Panier de fruits", "ALIMENTAIRE", 6, 8.0, "VIREMENT");
    }
}