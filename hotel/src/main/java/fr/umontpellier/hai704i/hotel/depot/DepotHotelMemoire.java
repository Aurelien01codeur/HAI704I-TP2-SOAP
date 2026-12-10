package fr.umontpellier.hai704i.hotel.depot;

import java.util.List;
import java.util.Set;

// Implementation du depot en memoire avec un jeu de donnees fictif.
public class DepotHotelMemoire implements DepotHotel {

    private final String nomHotel;
    private final String ville;
    private final int etoiles;
    private final Set<String> agencesPartenaires;
    private final List<ChambreDonnee> chambres;

    public DepotHotelMemoire(String nomHotel, String ville, int etoiles,
                             Set<String> agencesPartenaires, List<ChambreDonnee> chambres) {
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.etoiles = etoiles;
        this.agencesPartenaires = Set.copyOf(agencesPartenaires);
        this.chambres = List.copyOf(chambres);
    }

    public static DepotHotelMemoire jeuParDefaut() {
        return new DepotHotelMemoire(
            "Hotel Languedoc",
            "Montpellier",
            4,
            Set.of("AGENCE_SOLEIL", "AGENCE_AZUR"),
            List.of(
                new ChambreDonnee("101", "Chambre Standard", 2, 75.0),
                new ChambreDonnee("204", "Chambre Superieure", 3, 110.0),
                new ChambreDonnee("302", "Suite Familiale", 4, 165.0)
            )
        );
    }

    @Override
    public String getNomHotel() {
        return nomHotel;
    }

    @Override
    public String getVille() {
        return ville;
    }

    @Override
    public int getEtoiles() {
        return etoiles;
    }

    @Override
    public boolean estAgencePartenaire(String identifiantAgence) {
        return identifiantAgence != null && agencesPartenaires.contains(identifiantAgence.trim());
    }

    @Override
    public List<ChambreDonnee> listerChambres() {
        return chambres;
    }
}
