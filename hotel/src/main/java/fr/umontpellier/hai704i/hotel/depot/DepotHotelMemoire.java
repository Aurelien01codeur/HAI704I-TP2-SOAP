package fr.umontpellier.hai704i.hotel.depot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Implementation du depot en memoire avec un jeu de donnees fictif et etat de reservation.
public class DepotHotelMemoire implements DepotHotel {

    private final String nomHotel;
    private final String ville;
    private final int etoiles;
    private final Map<String, String> identifiantsMotsDePasse;
    private final List<ChambreDonnee> chambres;
    private final Map<String, ReservationEnregistree> reservationsParCle = new ConcurrentHashMap<>();
    private final List<ReservationEnregistree> reservationsActives = new ArrayList<>();

    public DepotHotelMemoire(String nomHotel, String ville, int etoiles,
                             Map<String, String> identifiantsMotsDePasse, List<ChambreDonnee> chambres) {
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.etoiles = etoiles;
        this.identifiantsMotsDePasse = Map.copyOf(identifiantsMotsDePasse);
        this.chambres = List.copyOf(chambres);
    }

    public static DepotHotelMemoire jeuParDefaut() {
        return new DepotHotelMemoire(
            "Hotel Languedoc",
            "Montpellier",
            4,
            Map.of(
                "AGENCE_SOLEIL", "mdp_soleil",
                "AGENCE_AZUR", "mdp_azur"
            ),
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
        return identifiantAgence != null && identifiantsMotsDePasse.containsKey(identifiantAgence.trim());
    }

    @Override
    public boolean verifierMotDePasseAgence(String identifiantAgence, String motDePasse) {
        if (identifiantAgence == null || motDePasse == null) {
            return false;
        }
        String attendu = identifiantsMotsDePasse.get(identifiantAgence.trim());
        return attendu != null && attendu.equals(motDePasse);
    }

    @Override
    public List<ChambreDonnee> listerChambres() {
        return chambres;
    }

    @Override
    public Optional<ChambreDonnee> trouverChambreParNumero(String numeroChambre) {
        if (numeroChambre == null) {
            return Optional.empty();
        }
        return chambres.stream()
                .filter(c -> c.getNumero().equalsIgnoreCase(numeroChambre.trim()))
                .findFirst();
    }

    @Override
    public synchronized Optional<ReservationEnregistree> trouverReservationParCle(String identifiantAgence, String cleIdempotence) {
        if (identifiantAgence == null || cleIdempotence == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(reservationsParCle.get(cleComposite(identifiantAgence.trim(), cleIdempotence.trim())));
    }

    @Override
    public synchronized boolean chambreDisponibleSurPeriode(String numeroChambre, LocalDate arrivee, LocalDate depart) {
        for (ReservationEnregistree r : reservationsActives) {
            if (r.getNumeroChambre().equalsIgnoreCase(numeroChambre)) {
                // Chevauchement si [arrivee, depart) intersecte [r.arrivee, r.depart)
                boolean chevauche = arrivee.isBefore(r.getDateDepart()) && depart.isAfter(r.getDateArrivee());
                if (chevauche) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public synchronized void enregistrerReservation(ReservationEnregistree reservation) {
        reservationsParCle.put(
            cleComposite(reservation.getIdentifiantAgence(), reservation.getCleIdempotence()),
            reservation
        );
        reservationsActives.add(reservation);
    }

    private String cleComposite(String agence, String cle) {
        return agence + "::" + cle;
    }
}
