package fr.umontpellier.hai704i.hotel.depot;

import java.time.LocalDate;

public class ReservationEnregistree {

    private final String referenceReservation;
    private final String cleIdempotence;
    private final String identifiantAgence;
    private final String numeroChambre;
    private final String categorieChambre;
    private final LocalDate dateArrivee;
    private final LocalDate dateDepart;
    private final String nomClient;
    private final String quatreDerniersChiffresCarte;
    private final double prixTotal;
    private final String empreinteDemande;

    public ReservationEnregistree(String referenceReservation, String cleIdempotence, String identifiantAgence,
                                  String numeroChambre, String categorieChambre, LocalDate dateArrivee,
                                  LocalDate dateDepart, String nomClient, String quatreDerniersChiffresCarte,
                                  double prixTotal, String empreinteDemande) {
        this.referenceReservation = referenceReservation;
        this.cleIdempotence = cleIdempotence;
        this.identifiantAgence = identifiantAgence;
        this.numeroChambre = numeroChambre;
        this.categorieChambre = categorieChambre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomClient = nomClient;
        this.quatreDerniersChiffresCarte = quatreDerniersChiffresCarte;
        this.prixTotal = prixTotal;
        this.empreinteDemande = empreinteDemande;
    }

    public String getReferenceReservation() { return referenceReservation; }
    public String getCleIdempotence() { return cleIdempotence; }
    public String getIdentifiantAgence() { return identifiantAgence; }
    public String getNumeroChambre() { return numeroChambre; }
    public String getCategorieChambre() { return categorieChambre; }
    public LocalDate getDateArrivee() { return dateArrivee; }
    public LocalDate getDateDepart() { return dateDepart; }
    public String getNomClient() { return nomClient; }
    public String getQuatreDerniersChiffresCarte() { return quatreDerniersChiffresCarte; }
    public double getPrixTotal() { return prixTotal; }
    public String getEmpreinteDemande() { return empreinteDemande; }
}
