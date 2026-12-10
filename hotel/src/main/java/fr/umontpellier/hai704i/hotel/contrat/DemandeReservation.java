package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlType;

@XmlType(propOrder = {
    "identifiantAgence", "motDePasse", "cleIdempotence",
    "identifiantOffre", "dateArrivee", "dateDepart",
    "nomClient", "nbPersonnes"
})
public class DemandeReservation {

    private String identifiantAgence;
    private String motDePasse;
    private String cleIdempotence;
    private String identifiantOffre;
    private String dateArrivee;
    private String dateDepart;
    private String nomClient;
    private int nbPersonnes;

    public DemandeReservation() {
    }

    public DemandeReservation(String identifiantAgence, String motDePasse, String cleIdempotence,
                              String identifiantOffre, String dateArrivee, String dateDepart,
                              String nomClient, int nbPersonnes) {
        this.identifiantAgence = identifiantAgence;
        this.motDePasse = motDePasse;
        this.cleIdempotence = cleIdempotence;
        this.identifiantOffre = identifiantOffre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomClient = nomClient;
        this.nbPersonnes = nbPersonnes;
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }

    public void setIdentifiantAgence(String identifiantAgence) {
        this.identifiantAgence = identifiantAgence;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public void setCleIdempotence(String cleIdempotence) {
        this.cleIdempotence = cleIdempotence;
    }

    public String getIdentifiantOffre() {
        return identifiantOffre;
    }

    public void setIdentifiantOffre(String identifiantOffre) {
        this.identifiantOffre = identifiantOffre;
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

    public String getNomClient() {
        return nomClient;
    }

    public void setNomClient(String nomClient) {
        this.nomClient = nomClient;
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }

    public void setNbPersonnes(int nbPersonnes) {
        this.nbPersonnes = nbPersonnes;
    }
}
