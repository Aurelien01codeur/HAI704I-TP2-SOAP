package fr.umontpellier.hai704i.hotel.depot;

import java.util.List;
import java.util.Optional;

// Interface d'acces aux donnees de l'hotel, independante du stockage et de SOAP.
public interface DepotHotel {

    String getNomHotel();

    String getVille();

    int getEtoiles();

    boolean estAgencePartenaire(String identifiantAgence);

    boolean verifierMotDePasseAgence(String identifiantAgence, String motDePasse);

    List<ChambreDonnee> listerChambres();

    Optional<ChambreDonnee> trouverChambreParNumero(String numeroChambre);

    Optional<ReservationEnregistree> trouverReservationParCle(String identifiantAgence, String cleIdempotence);

    boolean chambreDisponibleSurPeriode(String numeroChambre, java.time.LocalDate arrivee, java.time.LocalDate depart);

    void enregistrerReservation(ReservationEnregistree reservation);
}
