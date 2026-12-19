public class TotalCommande {

    private final double totalHT;
    private final double totalTTC;

    public TotalCommande(double totalHT, double totalTTC) {
        this.totalHT = totalHT;
        this.totalTTC = totalTTC;
    }

    public double getTotalHT() {
        return totalHT;
    }

    public double getTotalTTC() {
        return totalTTC;
    }
}