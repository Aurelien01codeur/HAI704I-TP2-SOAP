package fr.umontpellier.hai704i.hotel.metier;

import fr.umontpellier.hai704i.hotel.depot.ChambreDonnee;
import fr.umontpellier.hai704i.hotel.depot.DepotHotel;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Logique metier de l'hotel : aucune annotation SOAP ni dependance aux DTO du contrat.
public class ServiceMetierHotel {

    private final DepotHotel depot;

    public ServiceMetierHotel(DepotHotel depot) {
        this.depot = depot;
    }

    public List<OffreCalculee> rechercherOffres(CritereRechercheMetier critere) throws PartenariatRefuseException {
        String agence = (critere != null) ? critere.getIdentifiantAgence() : null;
        if (!depot.estAgencePartenaire(agence)) {
            String agPropre = (agence == null || agence.isBlank()) ? "<absente>" : agence.trim();
            throw new PartenariatRefuseException(
                "AGENCE_NON_PARTENAIRE",
                agPropre,
                "L'agence '" + agPropre + "' n'est pas partenaire de l'hotel " + depot.getNomHotel()
            );
        }

        if (critere.getVille() != null && !critere.getVille().isBlank()
                && !depot.getVille().equalsIgnoreCase(critere.getVille().trim())) {
            return List.of();
        }
        if (critere.getEtoilesMin() > depot.getEtoiles()) {
            return List.of();
        }

        long nuitees = 1;
        if (critere.getDateArrivee() != null && critere.getDateDepart() != null) {
            long jours = ChronoUnit.DAYS.between(critere.getDateArrivee(), critere.getDateDepart());
            if (jours <= 0) {
                return List.of();
            }
            nuitees = jours;
        }

        int personnesRequises = Math.max(1, critere.getNbPersonnes());
        List<OffreCalculee> resultats = new ArrayList<>();

        for (ChambreDonnee chambre : depot.listerChambres()) {
            if (chambre.getCapaciteMax() < personnesRequises) {
                continue;
            }
            double prixTotal = chambre.getPrixNuitDeBase() * nuitees;
            if (critere.getPrixMax() > 0 && prixTotal > critere.getPrixMax()) {
                continue;
            }
            String idOffre = depot.getNomHotel().replaceAll("\\s+", "").toUpperCase()
                    + "-" + chambre.getNumero() + "-" + nuitees + "N";
            resultats.add(new OffreCalculee(
                idOffre,
                depot.getNomHotel(),
                depot.getVille(),
                depot.getEtoiles(),
                chambre.getCategorie(),
                chambre.getCapaciteMax(),
                prixTotal
            ));
        }
        return resultats;
    }
}
