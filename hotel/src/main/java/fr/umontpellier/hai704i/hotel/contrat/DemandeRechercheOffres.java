package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"identifiantAgence", "ville", "dateArrivee", "dateDepart", "nbPersonnes", "etoilesMin", "prixMax"})
public class DemandeRechercheOffres {

    private String identifiantAgence;
    private String ville;
    private String dateArrivee;
    private String dateDepart;
    private int nbPersonnes;
    private int etoilesMin;
    private double prixMax;

    // Constructeur vide requis par JAXB pour la deserialisation XML
    public DemandeRechercheOffres() {
    }

    public DemandeRechercheOffres(String identifiantAgence, String ville, String dateArrivee, String dateDepart,
                                  int nbPersonnes, int etoilesMin, double prixMax) {
        this.identifiantAgence = identifiantAgence;
        this.ville = ville;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nbPersonnes = nbPersonnes;
        this.etoilesMin = etoilesMin;
        this.prixMax = prixMax;
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }

    public void setIdentifiantAgence(String identifiantAgence) {
        this.identifiantAgence = identifiantAgence;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getDateArrivee() {
        return dateArrivee;
    }

    public void setDateArrivee(String dateArrivee) {
        this.dateArrivee = dateArrivee;
    }

    public String getDateDepart() {
        return dateDepart;
    }

    public void setDateDepart(String dateDepart) {
        this.dateDepart = dateDepart;
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }

    public void setNbPersonnes(int nbPersonnes) {
        this.nbPersonnes = nbPersonnes;
    }

    public int getEtoilesMin() {
        return etoilesMin;
    }

    public void setEtoilesMin(int etoilesMin) {
        this.etoilesMin = etoilesMin;
    }

    public double getPrixMax() {
        return prixMax;
    }

    public void setPrixMax(double prixMax) {
        this.prixMax = prixMax;
    }
}
