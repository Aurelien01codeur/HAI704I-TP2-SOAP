package fr.umontpellier.hai704i.agence.client;

import fr.umontpellier.hai704i.agence.gen.AgenceNonPartenaireException;
import fr.umontpellier.hai704i.agence.gen.ConfirmationReservation;
import fr.umontpellier.hai704i.agence.gen.CoordonneesPaiement;
import fr.umontpellier.hai704i.agence.gen.DemandeRechercheOffres;
import fr.umontpellier.hai704i.agence.gen.DemandeReservation;
import fr.umontpellier.hai704i.agence.gen.ErreurPartenariat;
import fr.umontpellier.hai704i.agence.gen.ErreurReservation;
import fr.umontpellier.hai704i.agence.gen.OffreChambre;
import fr.umontpellier.hai704i.agence.gen.ReservationRefuseeException;
import fr.umontpellier.hai704i.agence.gen.ServiceHotel;
import fr.umontpellier.hai704i.agence.gen.ServiceHotelWeb;
import jakarta.xml.ws.BindingProvider;
import java.util.List;
import java.util.Map;

public class ClientSoapHotel {

    private static final int TIMEOUT_CONNEXION_MS = 3000;
    private static final int TIMEOUT_REQUETE_MS = 5000;

    private final String urlEndpoint;
    private final ServiceHotelWeb serviceFactory;

    public ClientSoapHotel(String urlEndpoint) {
        this.urlEndpoint = urlEndpoint;
        this.serviceFactory = new ServiceHotelWeb();
    }

    public String getUrlEndpoint() {
        return urlEndpoint;
    }

    private ServiceHotel creerPort() {
        ServiceHotel port = serviceFactory.getPointAccesHotelImplPort();
        Map<String, Object> ctx = ((BindingProvider) port).getRequestContext();
        ctx.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, urlEndpoint);
        // Delais d'attente Metro / JAX-WS pour eviter de figer l'agence
        ctx.put("com.sun.xml.ws.connect.timeout", TIMEOUT_CONNEXION_MS);
        ctx.put("com.sun.xml.ws.request.timeout", TIMEOUT_REQUETE_MS);
        return port;
    }

    public List<OffreChambre> rechercherOffres(String identifiantAgence, String ville,
                                             String dateArrivee, String dateDepart,
                                             int nbPersonnes, int etoilesMin, double prixMax)
            throws RefusPartenariatClientException {
        ServiceHotel port = creerPort();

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

    public ConfirmationReservation reserverOffre(String identifiantAgence, String motDePasse,
                                               String cleIdempotence, String identifiantOffre,
                                               String dateArrivee, String dateDepart,
                                               String nomVoyageur, String prenomVoyageur, int nbPersonnes,
                                               String numeroCarte, int moisExpiration, int anneeExpiration, String cvc)
            throws RefusReservationClientException {
        ServiceHotel port = creerPort();

        CoordonneesPaiement paiement = new CoordonneesPaiement();
        paiement.setNumeroCarte(numeroCarte);
        paiement.setMoisExpiration(moisExpiration);
        paiement.setAnneeExpiration(anneeExpiration);
        paiement.setCvc(cvc);

        DemandeReservation demande = new DemandeReservation();
        demande.setIdentifiantAgence(identifiantAgence);
        demande.setMotDePasse(motDePasse);
        demande.setCleIdempotence(cleIdempotence);
        demande.setIdentifiantOffre(identifiantOffre);
        demande.setDateArrivee(dateArrivee);
        demande.setDateDepart(dateDepart);
        demande.setNomVoyageur(nomVoyageur);
        demande.setPrenomVoyageur(prenomVoyageur);
        demande.setNbPersonnes(nbPersonnes);
        demande.setPaiement(paiement);

        try {
            return port.reserverOffre(demande);
        } catch (ReservationRefuseeException ex) {
            ErreurReservation info = ex.getFaultInfo();
            String code = (info != null && info.getCodeErreur() != null) ? info.getCodeErreur() : "REFUS_RESERVATION";
            String ag = (info != null && info.getIdentifiantAgence() != null) ? info.getIdentifiantAgence() : identifiantAgence;
            String cle = (info != null && info.getCleIdempotence() != null) ? info.getCleIdempotence() : cleIdempotence;
            String msg = (info != null && info.getMessageDetail() != null) ? info.getMessageDetail() : ex.getMessage();
            throw new RefusReservationClientException(code, ag, cle, msg);
        }
    }
}
