package fr.umontpellier.hai704i.hotel.metier;

public class OffreCalculee {

    private final String identifiantOffre;
    private final String nomHotel;
    private final String ville;
    private final int etoiles;
    private final String categorieChambre;
    private final int capaciteMax;
    private final double prixTotal;

    public OffreCalculee(String identifiantOffre, String nomHotel, String ville, int etoiles,
                         String categorieChambre, int capaciteMax, double prixTotal) {
        this.identifiantOffre = identifiantOffre;
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.etoiles = etoiles;
        this.categorieChambre = categorieChambre;
        this.capaciteMax = capaciteMax;
        this.prixTotal = prixTotal;
    }

    public String getIdentifiantOffre() {
        return identifiantOffre;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public String getVille() {
        return ville;
    }

    public int getEtoiles() {
        return etoiles;
    }

    public String getCategorieChambre() {
        return categorieChambre;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public double getPrixTotal() {
        return prixTotal;
    }
}
