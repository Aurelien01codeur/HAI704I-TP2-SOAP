package fr.umontpellier.hai704i.agence.metier;

public class ConfirmationAgence {

    private final String referenceReservation;
    private final String cleIdempotence;
    private final String nomHotel;
    private final String numeroChambre;
    private final String categorieChambre;
    private final String dateArrivee;
    private final String dateDepart;
    private final String nomClient;
    private final double prixTotal;
    private final String statut;

    public ConfirmationAgence(String referenceReservation, String cleIdempotence, String nomHotel,
                              String numeroChambre, String categorieChambre, String dateArrivee,
                              String dateDepart, String nomClient, double prixTotal, String statut) {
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

    public String getDateArrivee() {
        return dateArrivee;
    }

    public String getDateDepart() {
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
