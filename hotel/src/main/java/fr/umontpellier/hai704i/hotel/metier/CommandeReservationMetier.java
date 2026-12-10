package fr.umontpellier.hai704i.hotel.metier;

import java.time.LocalDate;

public class CommandeReservationMetier {

    private final String identifiantAgence;
    private final String motDePasse;
    private final String cleIdempotence;
    private final String identifiantOffre;
    private final LocalDate dateArrivee;
    private final LocalDate dateDepart;
    private final String nomClient;
    private final int nbPersonnes;

    public CommandeReservationMetier(String identifiantAgence, String motDePasse, String cleIdempotence,
                                     String identifiantOffre, LocalDate dateArrivee, LocalDate dateDepart,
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

    public String getMotDePasse() {
        return motDePasse;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public String getIdentifiantOffre() {
        return identifiantOffre;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public String getNomClient() {
        return nomClient;
    }

    public int getNbPersonnes() {
        return nbPersonnes;
    }
}
