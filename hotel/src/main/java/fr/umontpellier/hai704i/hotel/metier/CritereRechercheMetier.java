package fr.umontpellier.hai704i.hotel.metier;

import java.time.LocalDate;

public class CritereRechercheMetier {

    private final String identifiantAgence;
    private final String ville;
    private final LocalDate dateArrivee;
    private final LocalDate dateDepart;
    private final int nbPersonnes;
    private final int etoilesMin;
    private final double prixMax;

    public CritereRechercheMetier(String identifiantAgence, String ville, LocalDate dateArrivee, LocalDate dateDepart,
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

    public String getVille() {
        return ville;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }

    public int getEtoilesMin() {
        return etoilesMin;
    }

    public double getPrixMax() {
        return prixMax;
    }
}
