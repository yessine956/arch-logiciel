public class NotificationService {

    public void envoyerConfirmation(String client, String produit, double totalTTC) {
        System.out.println("EMAIL -> à " + client + " : votre commande de " + produit + " est confirmée (" + totalTTC + " €)");
    }
}