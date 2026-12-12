package fr.umontpellier.hai704i.hotel.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hotel_info")
public class HotelInfoEntite {

    @Id
    @Column(name = "code_hotel", nullable = false, length = 32)
    private String codeHotel;

    @Column(name = "nom_hotel", nullable = false, length = 120)
    private String nomHotel;

    @Column(name = "ville", nullable = false, length = 100)
    private String ville;

    @Column(name = "etoiles", nullable = false)
    private int etoiles;

    protected HotelInfoEntite() {
    }

    public HotelInfoEntite(String codeHotel, String nomHotel, String ville, int etoiles) {
        this.codeHotel = codeHotel;
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.etoiles = etoiles;
    }

    public String getCodeHotel() { return codeHotel; }
    public String getNomHotel() { return nomHotel; }
    public String getVille() { return ville; }
    public int getEtoiles() { return etoiles; }

    public void setNomHotel(String nomHotel) { this.nomHotel = nomHotel; }
    public void setVille(String ville) { this.ville = ville; }
    public void setEtoiles(int etoiles) { this.etoiles = etoiles; }
}
