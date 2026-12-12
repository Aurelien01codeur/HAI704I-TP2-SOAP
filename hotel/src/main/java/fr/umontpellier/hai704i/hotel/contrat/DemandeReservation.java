package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
    "identifiantAgence", "motDePasse", "cleIdempotence",
    "identifiantOffre", "dateArrivee", "dateDepart",
    "nomVoyageur", "prenomVoyageur", "nbPersonnes", "paiement"
})
public class DemandeReservation {

    private String identifiantAgence;
    private String motDePasse;
    private String cleIdempotence;
    private String identifiantOffre;
    private String dateArrivee;
    private String dateDepart;
    private String nomVoyageur;
    private String prenomVoyageur;
    private int nbPersonnes;
    private CoordonneesPaiement paiement;

    public DemandeReservation() {
    }

    public DemandeReservation(String identifiantAgence, String motDePasse, String cleIdempotence,
                              String identifiantOffre, String dateArrivee, String dateDepart,
                              String nomVoyageur, String prenomVoyageur, int nbPersonnes,
                              CoordonneesPaiement paiement) {
        this.identifiantAgence = identifiantAgence;
        this.motDePasse = motDePasse;
        this.cleIdempotence = cleIdempotence;
        this.identifiantOffre = identifiantOffre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomVoyageur = nomVoyageur;
        this.prenomVoyageur = prenomVoyageur;
        this.nbPersonnes = nbPersonnes;
        this.paiement = paiement;
    }

    public String getIdentifiantAgence() { return identifiantAgence; }
    public void setIdentifiantAgence(String identifiantAgence) { this.identifiantAgence = identifiantAgence; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getCleIdempotence() { return cleIdempotence; }
    public void setCleIdempotence(String cleIdempotence) { this.cleIdempotence = cleIdempotence; }
    public String getIdentifiantOffre() { return identifiantOffre; }
    public void setIdentifiantOffre(String identifiantOffre) { this.identifiantOffre = identifiantOffre; }
    public String getDateArrivee() { return dateArrivee; }
    public void setDateArrivee(String dateArrivee) { this.dateArrivee = dateArrivee; }
    public String getDateDepart() { return dateDepart; }
    public void setDateDepart(String dateDepart) { this.dateDepart = dateDepart; }
    public String getNomVoyageur() { return nomVoyageur; }
    public void setNomVoyageur(String nomVoyageur) { this.nomVoyageur = nomVoyageur; }
    public String getPrenomVoyageur() { return prenomVoyageur; }
    public void setPrenomVoyageur(String prenomVoyageur) { this.prenomVoyageur = prenomVoyageur; }
    public int getNbPersonnes() { return nbPersonnes; }
    public void setNbPersonnes(int nbPersonnes) { this.nbPersonnes = nbPersonnes; }
    public CoordonneesPaiement getPaiement() { return paiement; }
    public void setPaiement(CoordonneesPaiement paiement) { this.paiement = paiement; }
}
