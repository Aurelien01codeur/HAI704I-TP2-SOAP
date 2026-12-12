package fr.umontpellier.hai704i.hotel.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chambre")
public class ChambreEntite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero", nullable = false, unique = true, length = 20)
    private String numero;

    @Column(name = "categorie", nullable = false, length = 80)
    private String categorie;

    @Column(name = "capacite_max", nullable = false)
    private int capaciteMax;

    @Column(name = "prix_nuit_base", nullable = false)
    private double prixNuitDeBase;

    protected ChambreEntite() {
    }

    public ChambreEntite(String numero, String categorie, int capaciteMax, double prixNuitDeBase) {
        this.numero = numero;
        this.categorie = categorie;
        this.capaciteMax = capaciteMax;
        this.prixNuitDeBase = prixNuitDeBase;
    }

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public String getCategorie() { return categorie; }
    public int getCapaciteMax() { return capaciteMax; }
    public double getPrixNuitDeBase() { return prixNuitDeBase; }
}
