package fr.umontpellier.hai704i.hotel.adaptateur;

import fr.umontpellier.hai704i.hotel.contrat.AgenceNonPartenaireException;
import fr.umontpellier.hai704i.hotel.contrat.DemandeRechercheOffres;
import fr.umontpellier.hai704i.hotel.contrat.ErreurPartenariat;
import fr.umontpellier.hai704i.hotel.contrat.OffreChambre;
import fr.umontpellier.hai704i.hotel.contrat.ServiceHotel;
import fr.umontpellier.hai704i.hotel.depot.DepotHotelMemoire;
import fr.umontpellier.hai704i.hotel.metier.CritereRechercheMetier;
import fr.umontpellier.hai704i.hotel.metier.OffreCalculee;
import fr.umontpellier.hai704i.hotel.metier.PartenariatRefuseException;
import fr.umontpellier.hai704i.hotel.metier.ServiceMetierHotel;
import jakarta.jws.WebService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

// Adaptateur SOAP : traduit DTO <-> donnees metier et convertit les refus metier en fautes SOAP.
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
        CritereRechercheMetier critere = traduireDemande(demande);
        try {
            return serviceMetier.rechercherOffres(critere).stream()
                    .map(this::traduireOffre)
                    .toList();
        } catch (PartenariatRefuseException ex) {
            throw new AgenceNonPartenaireException(
                ex.getMessage(),
                new ErreurPartenariat(ex.getCodeErreur(), ex.getIdentifiantAgence(), ex.getMessage()),
                ex
            );
        }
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
