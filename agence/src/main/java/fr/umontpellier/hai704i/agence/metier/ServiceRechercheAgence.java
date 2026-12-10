package fr.umontpellier.hai704i.agence.metier;

import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.client.RefusPartenariatClientException;
import fr.umontpellier.hai704i.agence.gen.OffreChambre;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Logique metier de l'agence : agrege et trie les offres recues sans annotation SOAP.
public class ServiceRechercheAgence {

    private final String identifiantAgence;
    private final List<ClientSoapHotel> clientsHotels;

    public ServiceRechercheAgence(String identifiantAgence, List<ClientSoapHotel> clientsHotels) {
        this.identifiantAgence = identifiantAgence;
        this.clientsHotels = List.copyOf(clientsHotels);
    }

    public List<OffreAgence> rechercherOffres(String ville, String dateArrivee, String dateDepart,
                                            int nbPersonnes, int etoilesMin, double prixMax) {
        List<OffreAgence> offresAgregees = new ArrayList<>();
        for (ClientSoapHotel client : clientsHotels) {
            try {
                List<OffreChambre> recues = client.rechercherOffres(
                    identifiantAgence, ville, dateArrivee, dateDepart, nbPersonnes, etoilesMin, prixMax
                );
                for (OffreChambre o : recues) {
                    offresAgregees.add(new OffreAgence(
                        client.getUrlEndpoint(),
                        o.getIdentifiantOffre(),
                        o.getNomHotel(),
                        o.getVille(),
                        o.getEtoiles(),
                        o.getCategorieChambre(),
                        o.getCapaciteMax(),
                        o.getPrixTotal()
                    ));
                }
            } catch (RefusPartenariatClientException ex) {
                System.out.println("[Refus hotel " + client.getUrlEndpoint() + "] "
                        + ex.getCodeErreur() + " (" + ex.getIdentifiantAgence() + ") : " + ex.getMessage());
            } catch (RuntimeException ex) {
                System.out.println("[Indisponibilite hotel " + client.getUrlEndpoint() + "] " + ex.getMessage());
            }
        }
        offresAgregees.sort(Comparator.comparingDouble(OffreAgence::getPrixTotal));
        return offresAgregees;
    }
}
