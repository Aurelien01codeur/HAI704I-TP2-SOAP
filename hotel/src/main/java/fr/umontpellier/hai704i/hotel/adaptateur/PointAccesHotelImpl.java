package fr.umontpellier.hai704i.hotel.adaptateur;

import fr.umontpellier.hai704i.hotel.contrat.AgenceNonPartenaireException;
import fr.umontpellier.hai704i.hotel.contrat.ConfirmationReservation;
import fr.umontpellier.hai704i.hotel.contrat.DemandeRechercheOffres;
import fr.umontpellier.hai704i.hotel.contrat.DemandeReservation;
import fr.umontpellier.hai704i.hotel.contrat.ErreurPartenariat;
import fr.umontpellier.hai704i.hotel.contrat.ErreurReservation;
import fr.umontpellier.hai704i.hotel.contrat.OffreChambre;
import fr.umontpellier.hai704i.hotel.contrat.ReservationRefuseeException;
import fr.umontpellier.hai704i.hotel.contrat.ServiceHotel;
import fr.umontpellier.hai704i.hotel.depot.DepotHotelMemoire;
import fr.umontpellier.hai704i.hotel.metier.CommandeReservationMetier;
import fr.umontpellier.hai704i.hotel.metier.CritereRechercheMetier;
import fr.umontpellier.hai704i.hotel.metier.OffreCalculee;
import fr.umontpellier.hai704i.hotel.metier.PartenariatRefuseException;
import fr.umontpellier.hai704i.hotel.metier.RefusReservationMetierException;
import fr.umontpellier.hai704i.hotel.metier.ResultatReservationMetier;
import fr.umontpellier.hai704i.hotel.metier.ServiceMetierHotel;
import jakarta.jws.WebService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

// Adaptateur SOAP : traduit DTO <-> donnees metier, journalise les echanges et convertit les refus en fautes SOAP.
@WebService(
    endpointInterface = "fr.umontpellier.hai704i.hotel.contrat.ServiceHotel",
    targetNamespace = "http://hotel.hai704i.umontpellier.fr/",
    serviceName = "ServiceHotelWeb"
)
public class PointAccesHotelImpl implements ServiceHotel {

    private final ServiceMetierHotel serviceMetier;

    public PointAccesHotelImpl() {
        this(new ServiceMetierHotel(DepotHotelMemoire.jeuParDefaut()));
    }

    public PointAccesHotelImpl(ServiceMetierHotel serviceMetier) {
        this.serviceMetier = serviceMetier;
    }

    @Override
    public List<OffreChambre> rechercherOffres(DemandeRechercheOffres demande) throws AgenceNonPartenaireException {
        String agence = (demande != null) ? demande.getIdentifiantAgence() : "<null>";
        String ville = (demande != null) ? demande.getVille() : "<null>";
        log("RECHERCHE", "agence=" + agence + ", ville=" + ville);

        CritereRechercheMetier critere = traduireDemande(demande);
        try {
            List<OffreChambre> offres = serviceMetier.rechercherOffres(critere).stream()
                    .map(this::traduireOffre)
                    .toList();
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

        CommandeReservationMetier cmd = traduireReservation(demande);
        try {
            ResultatReservationMetier res = serviceMetier.reserverOffre(cmd);
            log("RESERVATION_OK", "ref=" + res.getReferenceReservation() + ", cle=" + res.getCleIdempotence()
                    + ", statut=" + res.getStatut());
            return new ConfirmationReservation(
                res.getReferenceReservation(),
                res.getCleIdempotence(),
                res.getNomHotel(),
                res.getNumeroChambre(),
                res.getCategorieChambre(),
                res.getDateArrivee() != null ? res.getDateArrivee().toString() : "",
                res.getDateDepart() != null ? res.getDateDepart().toString() : "",
                res.getNomClient(),
                res.getPrixTotal(),
                res.getStatut()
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

    private void log(String evenement, String details) {
        System.out.println("[" + LocalDateTime.now() + "] [" + evenement + "] " + details);
    }

    private CritereRechercheMetier traduireDemande(DemandeRechercheOffres demande) {
        if (demande == null) {
            return new CritereRechercheMetier(null, null, null, null, 1, 0, 0.0);
        }
        LocalDate arrivee = parserDate(demande.getDateArrivee());
        LocalDate depart = parserDate(demande.getDateDepart());
        return new CritereRechercheMetier(
            demande.getIdentifiantAgence(),
            demande.getVille(),
            arrivee,
            depart,
            demande.getNbPersonnes(),
            demande.getEtoilesMin(),
            demande.getPrixMax()
        );
    }

    private CommandeReservationMetier traduireReservation(DemandeReservation demande) {
        if (demande == null) {
            return new CommandeReservationMetier(null, null, null, null, null, null, null, 1);
        }
        return new CommandeReservationMetier(
            demande.getIdentifiantAgence(),
            demande.getMotDePasse(),
            demande.getCleIdempotence(),
            demande.getIdentifiantOffre(),
            parserDate(demande.getDateArrivee()),
            parserDate(demande.getDateDepart()),
            demande.getNomClient(),
            demande.getNbPersonnes()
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
            offre.getIdentifiantOffre(),
            offre.getNomHotel(),
            offre.getVille(),
            offre.getEtoiles(),
            offre.getCategorieChambre(),
            offre.getCapaciteMax(),
            offre.getPrixTotal()
        );
    }
}
