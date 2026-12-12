package fr.umontpellier.hai704i.hotel.configuration;

import fr.umontpellier.hai704i.hotel.adaptateur.PointAccesHotelImpl;
import fr.umontpellier.hai704i.hotel.depot.ChambreDonnee;
import fr.umontpellier.hai704i.hotel.depot.DepotHotel;
import fr.umontpellier.hai704i.hotel.depot.DepotHotelMemoire;
import fr.umontpellier.hai704i.hotel.metier.ServiceMetierHotel;
import fr.umontpellier.hai704i.hotel.persistance.jpa.DepotHotelJpa;
import jakarta.xml.ws.Endpoint;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.cxf.Bus;
import org.apache.cxf.jaxws.EndpointImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PublicationCxfConfiguration {

    @Bean
    @ConditionalOnProperty(name = "hotel.stockage", havingValue = "memoire")
    public DepotHotel depotHotelMemoire(
            @Value("${hotel.nom:Hotel Languedoc}") String nomHotel,
            @Value("${hotel.ville:Montpellier}") String ville,
            @Value("${hotel.etoiles:4}") int etoiles,
            @Value("${hotel.secrets.agence-soleil:CHANGE_ME_SOLEIL}") String secretSoleil,
            @Value("${hotel.secrets.agence-azur:CHANGE_ME_AZUR}") String secretAzur) {
        return new DepotHotelMemoire(
            nomHotel,
            ville,
            etoiles,
            secretsAgences(secretSoleil, secretAzur),
            chambresInitiales()
        );
    }

    @Bean
    @ConditionalOnProperty(name = "hotel.stockage", havingValue = "jpa", matchIfMissing = true)
    public CommandLineRunner amorcerStockageJpa(
            DepotHotelJpa depotHotelJpa,
            @Value("${hotel.nom:Hotel Languedoc}") String nomHotel,
            @Value("${hotel.ville:Montpellier}") String ville,
            @Value("${hotel.etoiles:4}") int etoiles,
            @Value("${hotel.secrets.agence-soleil:CHANGE_ME_SOLEIL}") String secretSoleil,
            @Value("${hotel.secrets.agence-azur:CHANGE_ME_AZUR}") String secretAzur) {
        return args -> {
            depotHotelJpa.initialiserSiVide(
                nomHotel, ville, etoiles,
                secretsAgences(secretSoleil, secretAzur),
                chambresInitiales()
            );
            System.out.println("Stockage JPA/H2 pret : " + depotHotelJpa.getNomHotel() + " (" + depotHotelJpa.getVille() + ")");
        };
    }

    @Bean
    public ServiceMetierHotel serviceMetierHotel(DepotHotel depotHotel) {
        return new ServiceMetierHotel(depotHotel);
    }

    @Bean
    public PointAccesHotelImpl pointAccesHotel(ServiceMetierHotel serviceMetierHotel) {
        return new PointAccesHotelImpl(serviceMetierHotel);
    }

    @Bean
    public Endpoint pointAccesSoapHotel(Bus bus, PointAccesHotelImpl pointAccesHotel,
                                     @Value("${hotel.service.adresse:/hotel}") String adresse) {
        EndpointImpl endpoint = new EndpointImpl(bus, pointAccesHotel);
        endpoint.publish(adresse);
        return endpoint;
    }

    private static Map<String, String> secretsAgences(String secretSoleil, String secretAzur) {
        Map<String, String> secrets = new LinkedHashMap<>();
        secrets.put("AGENCE_SOLEIL", secretSoleil);
        secrets.put("AGENCE_AZUR", secretAzur);
        return secrets;
    }

    private static List<ChambreDonnee> chambresInitiales() {
        return List.of(
            new ChambreDonnee("101", "Chambre Standard", 2, 75.0),
            new ChambreDonnee("204", "Chambre Superieure", 3, 110.0),
            new ChambreDonnee("302", "Suite Familiale", 4, 165.0)
        );
    }
}
