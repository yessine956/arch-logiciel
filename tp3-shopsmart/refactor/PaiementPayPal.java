public class PaiementPayPal implements ModePaiement {
    @Override
    public void payer(double montant) {
        System.out.println("Paiement par PayPal : redirection vers PayPal...");
        System.out.println("Paiement PayPal validé pour " + montant + " €");
    }
}