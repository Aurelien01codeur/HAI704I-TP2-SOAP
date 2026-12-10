package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.gen.AgenceNonPartenaireException;
import fr.umontpellier.hai704i.agence.gen.DemandeRechercheOffres;
import fr.umontpellier.hai704i.agence.gen.ErreurPartenariat;
import fr.umontpellier.hai704i.agence.gen.OffreChambre;
import fr.umontpellier.hai704i.agence.gen.ServiceHotel;
import fr.umontpellier.hai704i.agence.gen.ServiceHotelWeb;
import jakarta.xml.ws.BindingProvider;
import java.util.List;
import java.util.Map;

// Encapsule le proxy SOAP genere par wsimport et isole les types JAX-WS hors du metier.
public class ClientSoapHotel {

    private final String urlEndpoint;
    private final ServiceHotelWeb serviceFactory;

    public ClientSoapHotel(String urlEndpoint) {
        this.urlEndpoint = urlEndpoint;
        this.serviceFactory = new ServiceHotelWeb();
    }

    public String getUrlEndpoint() {
        return urlEndpoint;
    }

    public List<OffreChambre> rechercherOffres(String identifiantAgence, String ville,
                                             String dateArrivee, String dateDepart,
                                             int nbPersonnes, int etoilesMin, double prixMax)
            throws RefusPartenariatClientException {
        ServiceHotel port = serviceFactory.getPointAccesHotelImplPort();
        Map<String, Object> requestContext = ((BindingProvider) port).getRequestContext();
        requestContext.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, urlEndpoint);

        DemandeRechercheOffres demande = new DemandeRechercheOffres();
        demande.setIdentifiantAgence(identifiantAgence);
        demande.setVille(ville);
        demande.setDateArrivee(dateArrivee);
        demande.setDateDepart(dateDepart);
        demande.setNbPersonnes(nbPersonnes);
        demande.setEtoilesMin(etoilesMin);
        demande.setPrixMax(prixMax);

        try {
            return port.rechercherOffres(demande);
        } catch (AgenceNonPartenaireException ex) {
            ErreurPartenariat info = ex.getFaultInfo();
            String code = (info != null && info.getCodeErreur() != null) ? info.getCodeErreur() : "REFUS_PARTENARIAT";
            String ag = (info != null && info.getIdentifiantAgence() != null) ? info.getIdentifiantAgence() : identifiantAgence;
            String msg = (info != null && info.getMessageDetail() != null) ? info.getMessageDetail() : ex.getMessage();
            throw new RefusPartenariatClientException(code, ag, msg);
        }
    }
}
