package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
    "referenceReservation", "cleIdempotence", "nomHotel",
    "numeroChambre", "categorieChambre", "dateArrivee",
    "dateDepart", "nomClient", "prixTotal", "statut"
})
public class ConfirmationReservation {

    private String referenceReservation;
    private String cleIdempotence;
    private String nomHotel;
    private String numeroChambre;
    private String categorieChambre;
    private String dateArrivee;
    private String dateDepart;
    private String nomClient;
    private double prixTotal;
    private String statut;

    public ConfirmationReservation() {
    }

    public ConfirmationReservation(String referenceReservation, String cleIdempotence, String nomHotel,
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

    public void setReferenceReservation(String referenceReservation) {
        this.referenceReservation = referenceReservation;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public void setCleIdempotence(String cleIdempotence) {
        this.cleIdempotence = cleIdempotence;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public void setNomHotel(String nomHotel) {
        this.nomHotel = nomHotel;
    }

    public String getNumeroChambre() {
        return numeroChambre;
    }

    public void setNumeroChambre(String numeroChambre) {
        this.numeroChambre = numeroChambre;
    }

    public String getCategorieChambre() {
        return categorieChambre;
    }

    public void setCategorieChambre(String categorieChambre) {
        this.categorieChambre = categorieChambre;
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

    public double getPrixTotal() {
        return prixTotal;
    }

    public void setPrixTotal(double prixTotal) {
        this.prixTotal = prixTotal;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
