package fr.umontpellier.hai704i.hotel;

import fr.umontpellier.hai704i.hotel.adaptateur.PointAccesHotelImpl;
import fr.umontpellier.hai704i.hotel.depot.ChambreDonnee;
import fr.umontpellier.hai704i.hotel.depot.DepotHotelMemoire;
import fr.umontpellier.hai704i.hotel.metier.ServiceMetierHotel;
import jakarta.xml.ws.Endpoint;
import jakarta.xml.ws.soap.MTOMFeature;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class LancerHotel {

    public static void main(String[] args) {
        int port = (args.length > 0 && !args[0].isBlank()) ? Integer.parseInt(args[0].trim()) : 8091;
        String nomHotel = (args.length > 1 && !args[1].isBlank()) ? args[1].trim() : "Hotel Languedoc";
        String ville = (args.length > 2 && !args[2].isBlank()) ? args[2].trim() : "Montpellier";
        int etoiles = (args.length > 3 && !args[3].isBlank()) ? Integer.parseInt(args[3].trim()) : 4;
        String mdpSoleil = (args.length > 4 && !args[4].isBlank()) ? args[4] : "mdp_soleil";
        String mdpAzur = (args.length > 5 && !args[5].isBlank()) ? args[5] : "mdp_azur";

        double multiplicateur = Math.max(0.8, etoiles / 4.0);
        DepotHotelMemoire depot = new DepotHotelMemoire(
            nomHotel,
            ville,
            etoiles,
            Map.of(
                "AGENCE_SOLEIL", mdpSoleil,
                "AGENCE_AZUR", mdpAzur
            ),
            List.of(
                new ChambreDonnee("101", "Chambre Standard", 2, Math.round(75.0 * multiplicateur * 100.0) / 100.0),
                new ChambreDonnee("204", "Chambre Superieure", 3, Math.round(110.0 * multiplicateur * 100.0) / 100.0),
                new ChambreDonnee("302", "Suite Familiale", 4, Math.round(165.0 * multiplicateur * 100.0) / 100.0)
            )
        );

        String url = "http://localhost:" + port + "/hotel";
        Endpoint endpoint = Endpoint.create(new PointAccesHotelImpl(new ServiceMetierHotel(depot)), new MTOMFeature());
        endpoint.publish(url);
        System.out.println("[" + LocalDateTime.now() + "] Service '" + nomHotel + "' (" + ville + ", " + etoiles
                + "*) publie sur " + url + " (WSDL: " + url + "?wsdl)");
    }
}
