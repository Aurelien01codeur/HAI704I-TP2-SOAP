package fr.umontpellier.hai704i.hotel.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "agence_partenaire")
public class AgencePartenaireEntite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identifiant_agence", nullable = false, unique = true, length = 80)
    private String identifiantAgence;

    @Column(name = "sel_base64", nullable = false, length = 128)
    private String selBase64;

    @Column(name = "empreinte_base64", nullable = false, length = 256)
    private String empreinteBase64;

    @Column(name = "coefficient_tarif", nullable = false)
    private double coefficientTarif;

    protected AgencePartenaireEntite() {
    }

    public AgencePartenaireEntite(String identifiantAgence, String selBase64, String empreinteBase64, double coefficientTarif) {
        this.identifiantAgence = identifiantAgence;
        this.selBase64 = selBase64;
        this.empreinteBase64 = empreinteBase64;
        this.coefficientTarif = coefficientTarif;
    }

    public Long getId() { return id; }
    public String getIdentifiantAgence() { return identifiantAgence; }
    public String getSelBase64() { return selBase64; }
    public String getEmpreinteBase64() { return empreinteBase64; }
    public double getCoefficientTarif() { return coefficientTarif; }

    public void setSelBase64(String selBase64) { this.selBase64 = selBase64; }
    public void setEmpreinteBase64(String empreinteBase64) { this.empreinteBase64 = empreinteBase64; }
    public void setCoefficientTarif(double coefficientTarif) { this.coefficientTarif = coefficientTarif; }
}
