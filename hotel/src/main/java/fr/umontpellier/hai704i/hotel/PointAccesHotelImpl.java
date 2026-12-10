package fr.umontpellier.hai704i.hotel;

import fr.umontpellier.hai704i.hotel.contrat.DemandeRechercheOffres;
import fr.umontpellier.hai704i.hotel.contrat.OffreChambre;
import fr.umontpellier.hai704i.hotel.contrat.ServiceHotel;
import jakarta.jws.WebService;
import java.util.List;

@WebService(
    endpointInterface = "fr.umontpellier.hai704i.hotel.contrat.ServiceHotel",
    targetNamespace = "http://hotel.hai704i.umontpellier.fr/",
    serviceName = "ServiceHotelWeb"
)
public class PointAccesHotelImpl implements ServiceHotel {

    @Override
    public List<OffreChambre> rechercherOffres(DemandeRechercheOffres demande) {
        String ville = (demande != null && demande.getVille() != null && !demande.getVille().isBlank())
                ? demande.getVille()
                : "Montpellier";
        int etoiles = (demande != null && demande.getEtoilesMin() > 0)
                ? demande.getEtoilesMin()
                : 3;
        int capacite = (demande != null && demande.getNbPersonnes() > 0)
                ? demande.getNbPersonnes()
                : 2;
        double prix = (demande != null && demande.getPrixMax() > 0)
                ? Math.min(demande.getPrixMax(), 140.0)
                : 120.0;

        return List.of(
            new OffreChambre("OFF-101", "Hotel du Sud", ville, Math.max(etoiles, 3),
                             "Chambre Double", Math.max(capacite, 2), prix)
        );
    }
}
