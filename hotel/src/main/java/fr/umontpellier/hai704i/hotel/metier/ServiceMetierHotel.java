package fr.umontpellier.hai704i.hotel.metier;

import fr.umontpellier.hai704i.hotel.depot.ChambreDonnee;
import fr.umontpellier.hai704i.hotel.depot.DepotHotel;
import fr.umontpellier.hai704i.hotel.depot.ReservationEnregistree;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class ServiceMetierHotel {

    private final DepotHotel depot;
    private final AtomicInteger compteurReservations = new AtomicInteger(1000);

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
        double coeffAgence = depot.coefficientTarifAgence(agence.trim());
        List<OffreCalculee> resultats = new ArrayList<>();

        for (ChambreDonnee chambre : depot.listerChambres()) {
            if (chambre.getCapaciteMax() < personnesRequises) {
                continue;
            }
            double prixTotal = Math.round(chambre.getPrixNuitDeBase() * nuitees * coeffAgence * 100.0) / 100.0;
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

    public ResultatReservationMetier reserverOffre(CommandeReservationMetier cmd) throws RefusReservationMetierException {
        if (cmd == null) {
            throw new RefusReservationMetierException("DEMANDE_INVALIDE", "<absente>", "<absente>", "Demande de reservation absente.");
        }
        String agence = (cmd.getIdentifiantAgence() != null) ? cmd.getIdentifiantAgence().trim() : "";
        String cle = (cmd.getCleIdempotence() != null) ? cmd.getCleIdempotence().trim() : "";

        if (agence.isEmpty() || !depot.estAgencePartenaire(agence)) {
            throw new RefusReservationMetierException(
                "AGENCE_NON_PARTENAIRE",
                agence.isEmpty() ? "<absente>" : agence,
                cle.isEmpty() ? "<absente>" : cle,
                "L'agence '" + (agence.isEmpty() ? "<absente>" : agence) + "' n'est pas partenaire de " + depot.getNomHotel()
            );
        }
        if (!depot.verifierSecretAgence(agence, cmd.getSecretPresente())) {
            throw new RefusReservationMetierException(
                "AUTHENTIFICATION_ECHOUEE",
                agence,
                cle.isEmpty() ? "<absente>" : cle,
                "Secret invalide pour l'agence '" + agence + "'."
            );
        }
        if (cle.isEmpty()) {
            throw new RefusReservationMetierException(
                "CLE_IDEMPOTENCE_REQUISE",
                agence,
                "<absente>",
                "La cle d'idempotence est obligatoire pour reserver."
            );
        }
        if (cmd.getDateArrivee() == null || cmd.getDateDepart() == null
                || !cmd.getDateDepart().isAfter(cmd.getDateArrivee())) {
            throw new RefusReservationMetierException(
                "DATES_INVALIDES",
                agence,
                cle,
                "Les dates d'arrivee et de depart sont invalides ou incoherentes."
            );
        }
        String nom = (cmd.getNomVoyageur() != null) ? cmd.getNomVoyageur().trim() : "";
        String prenom = (cmd.getPrenomVoyageur() != null) ? cmd.getPrenomVoyageur().trim() : "";
        if (nom.isEmpty() || prenom.isEmpty()) {
            throw new RefusReservationMetierException(
                "VOYAGEUR_INVALIDE",
                agence,
                cle,
                "Le nom et le prenom du voyageur principal sont obligatoires."
            );
        }
        validerPaiementFictif(cmd, agence, cle);

        String numeroChambre = extraireNumeroChambre(cmd.getIdentifiantOffre());
        Optional<ChambreDonnee> optChambre = depot.trouverChambreParNumero(numeroChambre);
        if (optChambre.isEmpty()) {
            throw new RefusReservationMetierException(
                "OFFRE_INCONNUE",
                agence,
                cle,
                "Offre ou chambre introuvable pour l'identifiant '" + cmd.getIdentifiantOffre() + "'."
            );
        }

        ChambreDonnee chambre = optChambre.get();
        int personnes = Math.max(1, cmd.getNbPersonnes());
        if (chambre.getCapaciteMax() < personnes) {
            throw new RefusReservationMetierException(
                "CAPACITE_INSUFFISANTE",
                agence,
                cle,
                "La chambre " + chambre.getNumero() + " ne peut accueillir " + personnes + " personne(s)."
            );
        }

        long nuitees = ChronoUnit.DAYS.between(cmd.getDateArrivee(), cmd.getDateDepart());
        double coeffAgence = depot.coefficientTarifAgence(agence);
        double prixTotal = Math.round(chambre.getPrixNuitDeBase() * nuitees * coeffAgence * 100.0) / 100.0;
        String nomComplet = prenom + " " + nom;
        String empreinte = construireEmpreinte(agence, chambre.getNumero(), cmd.getDateArrivee(),
                cmd.getDateDepart(), nomComplet, personnes, prixTotal);

        synchronized (depot) {
            // Rejeu verifie avant la disponibilite : une demande deja confirmee a pu occuper la chambre
            Optional<ReservationEnregistree> existante = depot.trouverReservationParCle(agence, cle);
            if (existante.isPresent()) {
                ReservationEnregistree r = existante.get();
                if (!r.getEmpreinteDemande().equals(empreinte)) {
                    throw new RefusReservationMetierException(
                        "CONFLIT_IDEMPOTENCE",
                        agence,
                        cle,
                        "La cle d'idempotence '" + cle + "' a deja ete utilisee avec d'autres parametres."
                    );
                }
                return new ResultatReservationMetier(
                    r.getReferenceReservation(),
                    r.getCleIdempotence(),
                    depot.getNomHotel(),
                    r.getNumeroChambre(),
                    r.getCategorieChambre(),
                    r.getDateArrivee(),
                    r.getDateDepart(),
                    r.getNomClient(),
                    r.getPrixTotal(),
                    "CONFIRMEE_REJEU_IDEMPOTENT"
                );
            }

            if (!depot.chambreDisponibleSurPeriode(chambre.getNumero(), cmd.getDateArrivee(), cmd.getDateDepart())) {
                throw new RefusReservationMetierException(
                    "CHAMBRE_INDISPONIBLE",
                    agence,
                    cle,
                    "La chambre " + chambre.getNumero() + " n'est plus disponible sur la periode demandee."
                );
            }

            // Seuls les 4 derniers chiffres de la carte fictive sont conserves ; le CVC est ignore
            String quatreDerniers = masquerNumeroCarte(cmd.getNumeroCarte());
            String reference = "RES-" + depot.getNomHotel().replaceAll("\\s+", "").toUpperCase()
                    + "-" + compteurReservations.incrementAndGet();
            ReservationEnregistree nouvelle = new ReservationEnregistree(
                reference,
                cle,
                agence,
                chambre.getNumero(),
                chambre.getCategorie(),
                cmd.getDateArrivee(),
                cmd.getDateDepart(),
                nomComplet,
                quatreDerniers,
                prixTotal,
                empreinte
            );
            depot.enregistrerReservation(nouvelle);

            return new ResultatReservationMetier(
                nouvelle.getReferenceReservation(),
                nouvelle.getCleIdempotence(),
                depot.getNomHotel(),
                nouvelle.getNumeroChambre(),
                nouvelle.getCategorieChambre(),
                nouvelle.getDateArrivee(),
                nouvelle.getDateDepart(),
                nouvelle.getNomClient(),
                nouvelle.getPrixTotal(),
                "CONFIRMEE"
            );
        }
    }

    private void validerPaiementFictif(CommandeReservationMetier cmd, String agence, String cle)
            throws RefusReservationMetierException {
        String num = (cmd.getNumeroCarte() != null) ? cmd.getNumeroCarte().replaceAll("\\s+", "") : "";
        if (!num.matches("\\d{12,19}")) {
            throw new RefusReservationMetierException(
                "PAIEMENT_INVALIDE", agence, cle, "Numero de carte fictif invalide (12 a 19 chiffres)."
            );
        }
        int mois = cmd.getMoisExpiration();
        if (mois < 1 || mois > 12) {
            throw new RefusReservationMetierException(
                "PAIEMENT_INVALIDE", agence, cle, "Mois d'expiration invalide (1 a 12)."
            );
        }
        LocalDate aujourdHui = LocalDate.now();
        int annee = cmd.getAnneeExpiration();
        if (annee < aujourdHui.getYear()
                || (annee == aujourdHui.getYear() && mois < aujourdHui.getMonthValue())) {
            throw new RefusReservationMetierException(
                "PAIEMENT_INVALIDE", agence, cle, "Date d'expiration de carte revolue."
            );
        }
        String cvc = (cmd.getCvc() != null) ? cmd.getCvc().trim() : "";
        if (!cvc.matches("\\d{3,4}")) {
            throw new RefusReservationMetierException(
                "PAIEMENT_INVALIDE", agence, cle, "CVC invalide (3 ou 4 chiffres)."
            );
        }
    }

    private String masquerNumeroCarte(String numeroCarte) {
        if (numeroCarte == null) {
            return "****";
        }
        String chiffres = numeroCarte.replaceAll("\\D", "");
        if (chiffres.length() <= 4) {
            return chiffres;
        }
        return chiffres.substring(chiffres.length() - 4);
    }

    private String extraireNumeroChambre(String identifiantOffre) {
        if (identifiantOffre == null || identifiantOffre.isBlank()) {
            return "";
        }
        String[] parties = identifiantOffre.trim().split("-");
        if (parties.length >= 2) {
            return parties[1].trim();
        }
        return identifiantOffre.trim();
    }

    private String construireEmpreinte(String agence, String numChambre, LocalDate arrivee,
                                       LocalDate depart, String client, int personnes, double prix) {
        return agence + "|" + numChambre + "|" + arrivee + "|" + depart + "|" + client.toLowerCase() + "|" + personnes + "|" + prix;
    }
}
