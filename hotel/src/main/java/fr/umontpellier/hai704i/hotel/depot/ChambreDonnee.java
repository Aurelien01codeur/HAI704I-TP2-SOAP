package fr.umontpellier.hai704i.hotel.depot;

// Representation interne d'une chambre stockee par l'hotel (hors contrat SOAP).
public class ChambreDonnee {

    private final String numero;
    private final String categorie;
    private final int capaciteMax;
    private final double prixNuitDeBase;

    public ChambreDonnee(String numero, String categorie, int capaciteMax, double prixNuitDeBase) {
        this.numero = numero;
        this.categorie = categorie;
        this.capaciteMax = capaciteMax;
        this.prixNuitDeBase = prixNuitDeBase;
    }

    public String getNumero() {
        return numero;
    }

    public String getCategorie() {
        return categorie;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public double getPrixNuitDeBase() {
        return prixNuitDeBase;
    }
}
