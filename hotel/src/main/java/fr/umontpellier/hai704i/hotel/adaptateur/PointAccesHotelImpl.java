package fr.umontpellier.hai704i.hotel.adaptateur;

import fr.umontpellier.hai704i.hotel.contrat.*;
import fr.umontpellier.hai704i.hotel.depot.DepotHotelMemoire;
import fr.umontpellier.hai704i.hotel.metier.*;
import jakarta.jws.WebService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebService(
    endpointInterface = "fr.umontpellier.hai704i.hotel.contrat.ServiceHotel",
    targetNamespace = "http://hotel.hai704i.umontpellier.fr/",
    serviceName = "ServiceHotelWeb"
)
public class PointAccesHotelImpl implements ServiceHotel {

    private final ServiceMetierHotel serviceMetier;

    public PointAccesHotelImpl() {
        this.serviceMetier = new ServiceMetierHotel(DepotHotelMemoire.jeuParDefaut());
    }

    public PointAccesHotelImpl(ServiceMetierHotel serviceMetier) {
        this.serviceMetier = serviceMetier;
    }

    @Override
    public List<OffreChambre> rechercherOffres(DemandeRechercheOffres demande) throws AgenceNonPartenaireException {
        String agence = (demande != null) ? demande.getIdentifiantAgence() : "<null>";
        String ville = (demande != null) ? demande.getVille() : "<null>";
        log("RECHERCHE", "agence=" + agence + ", ville=" + ville);
        try {
            List<OffreChambre> offres = serviceMetier.rechercherOffres(traduireDemande(demande)).stream()
                    .map(this::traduireOffre).toList();
            log("RECHERCHE_OK", "agence=" + agence + ", nbOffres=" + offres.size());
            return offres;
        } catch (PartenariatRefuseException ex) {
            log("RECHERCHE_REFUS", "agence=" + agence + ", code=" + ex.getCodeErreur());
            throw new AgenceNonPartenaireException(
                ex.getMessage(),
                new ErreurPartenariat(ex.getCodeErreur(), ex.getIdentifiantAgence(), ex.getMessage()),
                ex
            );
        }
    }

    @Override
    public ConfirmationReservation reserverOffre(DemandeReservation demande) throws ReservationRefuseeException {
        String agence = (demande != null) ? demande.getIdentifiantAgence() : "<null>";
        String cle = (demande != null) ? demande.getCleIdempotence() : "<null>";
        String offre = (demande != null) ? demande.getIdentifiantOffre() : "<null>";
        log("RESERVATION", "agence=" + agence + ", cle=" + cle + ", offre=" + offre);
        try {
            ResultatReservationMetier res = serviceMetier.reserverOffre(traduireReservation(demande));
            log("RESERVATION_OK", "ref=" + res.getReferenceReservation() + ", cle=" + res.getCleIdempotence()
                    + ", statut=" + res.getStatut());
            return new ConfirmationReservation(
                res.getReferenceReservation(), res.getCleIdempotence(), res.getNomHotel(),
                res.getNumeroChambre(), res.getCategorieChambre(),
                res.getDateArrivee() != null ? res.getDateArrivee().toString() : "",
                res.getDateDepart() != null ? res.getDateDepart().toString() : "",
                res.getNomClient(), res.getPrixTotal(), res.getStatut()
            );
        } catch (RefusReservationMetierException ex) {
            log("RESERVATION_REFUS", "agence=" + agence + ", cle=" + cle + ", code=" + ex.getCodeErreur());
            throw new ReservationRefuseeException(
                ex.getMessage(),
                new ErreurReservation(ex.getCodeErreur(), ex.getIdentifiantAgence(), ex.getCleIdempotence(), ex.getMessage()),
                ex
            );
        }
    }

    @Override
    public byte[] recupererPhotoChambre(String identifiantAgence, String numeroChambre)
            throws AgenceNonPartenaireException {
        String ag = (identifiantAgence != null) ? identifiantAgence.trim() : "";
        String num = (numeroChambre != null) ? numeroChambre.trim() : "101";
        log("PHOTO_CHAMBRE", "agence=" + ag + ", chambre=" + num);
        try {
            return serviceMetier.recupererPhotoChambre(ag, num);
        } catch (PartenariatRefuseException ex) {
            log("PHOTO_REFUS", "agence=" + ag + ", code=" + ex.getCodeErreur());
            throw new AgenceNonPartenaireException(
                ex.getMessage(),
                new ErreurPartenariat(ex.getCodeErreur(), ex.getIdentifiantAgence(), ex.getMessage()),
                ex
            );
        }
    }

    private void log(String evenement, String details) {
        System.out.println("[" + LocalDateTime.now() + "] [" + evenement + "] " + details);
    }

    private CritereRechercheMetier traduireDemande(DemandeRechercheOffres demande) {
        if (demande == null) {
            return new CritereRechercheMetier(null, null, null, null, 1, 0, 0.0);
        }
        return new CritereRechercheMetier(
            demande.getIdentifiantAgence(), demande.getVille(),
            parserDate(demande.getDateArrivee()), parserDate(demande.getDateDepart()),
            demande.getNbPersonnes(), demande.getEtoilesMin(), demande.getPrixMax()
        );
    }

    private CommandeReservationMetier traduireReservation(DemandeReservation demande) {
        if (demande == null) {
            return new CommandeReservationMetier(null, null, null, null, null, null, null, null, 1, null, 0, 0, null);
        }
        CoordonneesPaiement p = demande.getPaiement();
        return new CommandeReservationMetier(
            demande.getIdentifiantAgence(), demande.getMotDePasse(), demande.getCleIdempotence(),
            demande.getIdentifiantOffre(), parserDate(demande.getDateArrivee()), parserDate(demande.getDateDepart()),
            demande.getNomVoyageur(), demande.getPrenomVoyageur(), demande.getNbPersonnes(),
            p != null ? p.getNumeroCarte() : null,
            p != null ? p.getMoisExpiration() : 0,
            p != null ? p.getAnneeExpiration() : 0,
            p != null ? p.getCvc() : null
        );
    }

    private LocalDate parserDate(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private OffreChambre traduireOffre(OffreCalculee offre) {
        return new OffreChambre(
            offre.getIdentifiantOffre(), offre.getNomHotel(), offre.getVille(),
            offre.getEtoiles(), offre.getCategorieChambre(),
            offre.getCapaciteMax(), offre.getPrixTotal()
        );
    }
}
