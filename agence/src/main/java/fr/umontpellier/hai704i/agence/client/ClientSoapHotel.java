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
import jakarta.xml.ws.soap.SOAPBinding;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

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

    private ServiceHotel creerPort(boolean mtomActif) {
        ServiceHotel port = serviceFactory.getPointAccesHotelImplPort();
        BindingProvider bp = (BindingProvider) port;
        Map<String, Object> ctx = bp.getRequestContext();
        ctx.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, urlEndpoint);
        // Delais explicites pour eviter qu'un hotel injoignable ne bloque l'agence.
        ctx.put("com.sun.xml.ws.connect.timeout", TIMEOUT_CONNEXION_MS);
        ctx.put("com.sun.xml.ws.request.timeout", TIMEOUT_REQUETE_MS);
        if (bp.getBinding() instanceof SOAPBinding soapBinding) {
            soapBinding.setMTOMEnabled(mtomActif);
        }
        return port;
    }

    public List<OffreChambre> rechercherOffres(String identifiantAgence, String ville,
                                             String dateArrivee, String dateDepart,
                                             int nbPersonnes, int etoilesMin, double prixMax)
            throws RefusPartenariatClientException {
        ServiceHotel port = creerPort(false);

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
        ServiceHotel port = creerPort(false);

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

    public byte[] recupererPhotoChambre(String identifiantAgence, String numeroChambre, boolean mtomActif)
            throws RefusPartenariatClientException {
        ServiceHotel port = creerPort(mtomActif);
        try {
            Image image = port.recupererPhotoChambre(identifiantAgence, numeroChambre);
            return imageVersOctetsPng(image);
        } catch (AgenceNonPartenaireException ex) {
            ErreurPartenariat info = ex.getFaultInfo();
            String code = (info != null && info.getCodeErreur() != null) ? info.getCodeErreur() : "REFUS_PARTENARIAT";
            String ag = (info != null && info.getIdentifiantAgence() != null) ? info.getIdentifiantAgence() : identifiantAgence;
            String msg = (info != null && info.getMessageDetail() != null) ? info.getMessageDetail() : ex.getMessage();
            throw new RefusPartenariatClientException(code, ag, msg);
        }
    }

    private static byte[] imageVersOctetsPng(Image image) {
        if (image == null) {
            return new byte[0];
        }
        BufferedImage buffered;
        if (image instanceof BufferedImage bi) {
            buffered = bi;
        } else {
            int w = Math.max(1, image.getWidth(null));
            int h = Math.max(1, image.getHeight(null));
            buffered = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = buffered.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(buffered, "png", baos);
            return baos.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Erreur conversion image en PNG", ex);
        }
    }
}
