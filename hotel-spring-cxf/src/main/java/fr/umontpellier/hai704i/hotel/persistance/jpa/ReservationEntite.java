package fr.umontpellier.hai704i.hotel.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(
    name = "reservation",
    uniqueConstraints = @UniqueConstraint(columnNames = {"identifiant_agence", "cle_idempotence"})
)
public class ReservationEntite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_reservation", nullable = false, unique = true, length = 80)
    private String referenceReservation;

    @Column(name = "identifiant_agence", nullable = false, length = 80)
    private String identifiantAgence;

    @Column(name = "cle_idempotence", nullable = false, length = 120)
    private String cleIdempotence;

    @Column(name = "numero_chambre", nullable = false, length = 20)
    private String numeroChambre;

    @Column(name = "categorie_chambre", nullable = false, length = 80)
    private String categorieChambre;

    @Column(name = "date_arrivee", nullable = false)
    private LocalDate dateArrivee;

    @Column(name = "date_depart", nullable = false)
    private LocalDate dateDepart;

    @Column(name = "nom_client", nullable = false, length = 160)
    private String nomClient;

    @Column(name = "quatre_derniers_chiffres", nullable = false, length = 8)
    private String quatreDerniersChiffresCarte;

    @Column(name = "prix_total", nullable = false)
    private double prixTotal;

    @Column(name = "empreinte_demande", nullable = false, length = 128)
    private String empreinteDemande;

    protected ReservationEntite() {
    }

    public ReservationEntite(String referenceReservation, String identifiantAgence, String cleIdempotence,
                             String numeroChambre, String categorieChambre, LocalDate dateArrivee,
                             LocalDate dateDepart, String nomClient, String quatreDerniersChiffresCarte,
                             double prixTotal, String empreinteDemande) {
        this.referenceReservation = referenceReservation;
        this.identifiantAgence = identifiantAgence;
        this.cleIdempotence = cleIdempotence;
        this.numeroChambre = numeroChambre;
        this.categorieChambre = categorieChambre;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.nomClient = nomClient;
        this.quatreDerniersChiffresCarte = quatreDerniersChiffresCarte;
        this.prixTotal = prixTotal;
        this.empreinteDemande = empreinteDemande;
    }

    public Long getId() { return id; }
    public String getReferenceReservation() { return referenceReservation; }
    public String getIdentifiantAgence() { return identifiantAgence; }
    public String getCleIdempotence() { return cleIdempotence; }
    public String getNumeroChambre() { return numeroChambre; }
    public String getCategorieChambre() { return categorieChambre; }
    public LocalDate getDateArrivee() { return dateArrivee; }
    public LocalDate getDateDepart() { return dateDepart; }
    public String getNomClient() { return nomClient; }
    public String getQuatreDerniersChiffresCarte() { return quatreDerniersChiffresCarte; }
    public double getPrixTotal() { return prixTotal; }
    public String getEmpreinteDemande() { return empreinteDemande; }
}
