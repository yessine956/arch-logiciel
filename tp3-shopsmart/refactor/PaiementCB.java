public class PaiementCB implements ModePaiement {
    @Override
    public void payer(double montant) {
        System.out.println("Paiement par carte bancaire : vérification du numéro...");
        System.out.println("Paiement CB validé pour " + montant + " €");
    }
}