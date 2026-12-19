public class FactureService {

    public void afficher(String client, String produit, String categorie, int quantite, TotalCommande total) {
        System.out.println("--- FACTURE ---");
        System.out.println("Client : " + client);
        System.out.println("Produit : " + produit + " (" + categorie + ") x" + quantite);
        System.out.println("Total HT : " + total.getTotalHT() + " €");
        System.out.println("Total TTC : " + total.getTotalTTC() + " €");
    }
}