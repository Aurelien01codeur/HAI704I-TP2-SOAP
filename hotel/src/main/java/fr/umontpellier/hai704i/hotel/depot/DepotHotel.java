package fr.umontpellier.hai704i.hotel.depot;

import java.util.List;

// Interface d'acces aux donnees de l'hotel, independante du stockage et de SOAP.
public interface DepotHotel {

    String getNomHotel();

    String getVille();

    int getEtoiles();

    boolean estAgencePartenaire(String identifiantAgence);

    List<ChambreDonnee> listerChambres();
}
