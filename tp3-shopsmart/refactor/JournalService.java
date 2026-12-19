public class JournalService {

    public void journaliser(String client, String produit, String modePaiement) {
        System.out.println("LOG -> " + client + " a commandé " + produit + " (" + modePaiement + ") le " + java.time.LocalDate.now());
    }
}