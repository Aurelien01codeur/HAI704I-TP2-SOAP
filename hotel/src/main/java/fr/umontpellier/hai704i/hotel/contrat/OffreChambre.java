package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"identifiantOffre", "nomHotel", "ville", "etoiles", "categorieChambre", "capaciteMax", "prixTotal"})
public class OffreChambre {

    private String identifiantOffre;
    private String nomHotel;
    private String ville;
    private int etoiles;
    private String categorieChambre;
    private int capaciteMax;
    private double prixTotal;

    public OffreChambre() {
    }

    public OffreChambre(String identifiantOffre, String nomHotel, String ville, int etoiles,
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

    public void setIdentifiantOffre(String identifiantOffre) {
        this.identifiantOffre = identifiantOffre;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public void setNomHotel(String nomHotel) {
        this.nomHotel = nomHotel;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public int getEtoiles() {
        return etoiles;
    }

    public void setEtoiles(int etoiles) {
        this.etoiles = etoiles;
    }

    public String getCategorieChambre() {
        return categorieChambre;
    }

    public void setCategorieChambre(String categorieChambre) {
        this.categorieChambre = categorieChambre;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public double getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(double prixTotal) {
        this.prixTotal = prixTotal;
    }
}
