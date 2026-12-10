package fr.umontpellier.hai704i.hotel.metier;

import java.time.LocalDate;

public class ResultatReservationMetier {

    private final String referenceReservation;
    private final String cleIdempotence;
    private final String nomHotel;
    private final String numeroChambre;
    private final String categorieChambre;
    private final LocalDate dateArrivee;
    private final LocalDate dateDepart;
    private final String nomClient;
    private final double prixTotal;
    private final String statut;

    public ResultatReservationMetier(String referenceReservation, String cleIdempotence, String nomHotel,
                                       String numeroChambre, String categorieChambre, LocalDate dateArrivee,
                                       LocalDate dateDepart, String nomClient, double prixTotal, String statut) {
        this.referenceReservation = referenceReservation;
        this.cleIdempotence = cleIdempotence;
        this.nomHotel = nomHotel;
        this.numeroChambre = numeroChambre;
        this.categorieChambre = categorieChambre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomClient = nomClient;
        this.prixTotal = prixTotal;
        this.statut = statut;
    }

    public String getReferenceReservation() {
        return referenceReservation;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public String getNumeroChambre() {
        return numeroChambre;
    }

    public String getCategorieChambre() {
        return categorieChambre;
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

    public double getPrixTotal() {
        return prixTotal;
    }

    public String getStatut() {
        return statut;
    }
}
