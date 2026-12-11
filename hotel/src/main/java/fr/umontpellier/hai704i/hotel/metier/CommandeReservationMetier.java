package fr.umontpellier.hai704i.hotel.metier;

import java.time.LocalDate;

public class CommandeReservationMetier {

    private final String identifiantAgence;
    private final String secretPresente;
    private final String cleIdempotence;
    private final String identifiantOffre;
    private final LocalDate dateArrivee;
    private final LocalDate dateDepart;
    private final String nomVoyageur;
    private final String prenomVoyageur;
    private final int nbPersonnes;
    private final String numeroCarte;
    private final int moisExpiration;
    private final int anneeExpiration;
    private final String cvc;

    public CommandeReservationMetier(String identifiantAgence, String secretPresente, String cleIdempotence,
                                     String identifiantOffre, LocalDate dateArrivee, LocalDate dateDepart,
                                     String nomVoyageur, String prenomVoyageur, int nbPersonnes,
                                     String numeroCarte, int moisExpiration, int anneeExpiration, String cvc) {
        this.identifiantAgence = identifiantAgence;
        this.secretPresente = secretPresente;
        this.cleIdempotence = cleIdempotence;
        this.identifiantOffre = identifiantOffre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomVoyageur = nomVoyageur;
        this.prenomVoyageur = prenomVoyageur;
        this.nbPersonnes = nbPersonnes;
        this.numeroCarte = numeroCarte;
        this.moisExpiration = moisExpiration;
        this.anneeExpiration = anneeExpiration;
        this.cvc = cvc;
    }

    public String getIdentifiantAgence() { return identifiantAgence; }
    public String getSecretPresente() { return secretPresente; }
    public String getCleIdempotence() { return cleIdempotence; }
    public String getIdentifiantOffre() { return identifiantOffre; }
    public LocalDate getDateArrivee() { return dateArrivee; }
    public LocalDate getDateDepart() { return dateDepart; }
    public String getNomVoyageur() { return nomVoyageur; }
    public String getPrenomVoyageur() { return prenomVoyageur; }
    public int getNbPersonnes() { return nbPersonnes; }
    public String getNumeroCarte() { return numeroCarte; }
    public int getMoisExpiration() { return moisExpiration; }
    public int getAnneeExpiration() { return anneeExpiration; }
    public String getCvc() { return cvc; }
}
