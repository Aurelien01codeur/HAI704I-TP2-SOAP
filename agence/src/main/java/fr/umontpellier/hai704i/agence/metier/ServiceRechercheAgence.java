package fr.umontpellier.hai704i.agence.metier;

import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.client.RefusPartenariatClientException;
import fr.umontpellier.hai704i.agence.client.RefusReservationClientException;
import fr.umontpellier.hai704i.agence.gen.ConfirmationReservation;
import fr.umontpellier.hai704i.agence.gen.OffreChambre;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ServiceRechercheAgence {

    private final String identifiantAgence;
    private final String motDePasse;
    private final List<ClientSoapHotel> clientsHotels;

    public ServiceRechercheAgence(String identifiantAgence, String motDePasse, List<ClientSoapHotel> clientsHotels) {
        this.identifiantAgence = identifiantAgence;
        this.motDePasse = motDePasse;
        this.clientsHotels = List.copyOf(clientsHotels);
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }

    public List<String> getUrlsHotels() {
        return clientsHotels.stream().map(ClientSoapHotel::getUrlEndpoint).toList();
    }

    private ClientSoapHotel selectionnerClient(String urlHotel) {
        for (ClientSoapHotel c : clientsHotels) {
            if (urlHotel == null || urlHotel.isBlank() || c.getUrlEndpoint().equals(urlHotel.trim())) {
                return c;
            }
        }
        return clientsHotels.isEmpty() ? null : clientsHotels.get(0);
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

    public ConfirmationAgence reserverOffre(String urlHotel, String cleIdempotence, String identifiantOffre,
                                            String dateArrivee, String dateDepart,
                                            String nomVoyageur, String prenomVoyageur, int nbPersonnes,
                                            String numeroCarte, int moisExpiration, int anneeExpiration, String cvc)
            throws RefusReservationClientException {
        ClientSoapHotel cible = selectionnerClient(urlHotel);
        if (cible == null) {
            throw new RefusReservationClientException("AUCUN_HOTEL", identifiantAgence, cleIdempotence, "Aucun hotel configure.");
        }

        ConfirmationReservation conf = cible.reserverOffre(
            identifiantAgence, motDePasse, cleIdempotence, identifiantOffre,
            dateArrivee, dateDepart, nomVoyageur, prenomVoyageur, nbPersonnes,
            numeroCarte, moisExpiration, anneeExpiration, cvc
        );
        return new ConfirmationAgence(
            conf.getReferenceReservation(),
            conf.getCleIdempotence(),
            conf.getNomHotel(),
            conf.getNumeroChambre(),
            conf.getCategorieChambre(),
            conf.getDateArrivee(),
            conf.getDateDepart(),
            conf.getNomClient(),
            conf.getPrixTotal(),
            conf.getStatut()
        );
    }

    public byte[] recupererPhotoChambre(String urlHotel, String numeroChambre, boolean mtomActif)
            throws RefusPartenariatClientException {
        ClientSoapHotel cible = selectionnerClient(urlHotel);
        if (cible == null) {
            throw new RefusPartenariatClientException("AUCUN_HOTEL", identifiantAgence, "Aucun hotel configure.");
        }
        return cible.recupererPhotoChambre(identifiantAgence, numeroChambre, mtomActif);
    }
}
