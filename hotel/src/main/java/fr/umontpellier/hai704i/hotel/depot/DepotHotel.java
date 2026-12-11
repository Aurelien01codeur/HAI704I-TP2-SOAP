package fr.umontpellier.hai704i.hotel.depot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DepotHotel {

    String getNomHotel();

    String getVille();

    int getEtoiles();

    boolean estAgencePartenaire(String identifiantAgence);

    boolean verifierSecretAgence(String identifiantAgence, String secretPresente);

    double coefficientTarifAgence(String identifiantAgence);

    List<ChambreDonnee> listerChambres();

    Optional<ChambreDonnee> trouverChambreParNumero(String numeroChambre);

    Optional<ReservationEnregistree> trouverReservationParCle(String identifiantAgence, String cleIdempotence);

    boolean chambreDisponibleSurPeriode(String numeroChambre, LocalDate arrivee, LocalDate depart);

    void enregistrerReservation(ReservationEnregistree reservation);
}
