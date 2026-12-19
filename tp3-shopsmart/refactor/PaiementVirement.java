public class PaiementVirement implements ModePaiement {
    @Override
    public void payer(double montant) {
        System.out.println("Paiement par virement : génération des coordonnées bancaires...");
        System.out.println("Virement en attente de confirmation pour " + montant + " €");
    }
}