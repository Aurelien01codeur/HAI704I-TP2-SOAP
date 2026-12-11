package fr.umontpellier.hai704i.agence.cli;

import fr.umontpellier.hai704i.agence.client.RefusReservationClientException;
import fr.umontpellier.hai704i.agence.metier.ConfirmationAgence;
import fr.umontpellier.hai704i.agence.metier.OffreAgence;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleAgence {

    private final String identifiantAgence;
    private final ServiceRechercheAgence serviceRecherche;
    private final List<OffreAgence> dernieresOffres = new ArrayList<>();

    public ConsoleAgence(String identifiantAgence, ServiceRechercheAgence serviceRecherche) {
        this.identifiantAgence = identifiantAgence;
        this.serviceRecherche = serviceRecherche;
    }

    public void demarrer() {
        System.out.println("=== Console Agence (" + identifiantAgence + ") ===");
        System.out.println("Commandes : 'recherche' | 'reserver' | 'quitter'");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\n> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String ligne = scanner.nextLine().trim();
                if (ligne.isEmpty()) {
                    continue;
                }
                if (ligne.equalsIgnoreCase("quitter") || ligne.equalsIgnoreCase("exit")) {
                    System.out.println("Fermeture de la console agence.");
                    break;
                }
                if (ligne.equalsIgnoreCase("recherche")) {
                    executerRecherche(scanner);
                } else if (ligne.equalsIgnoreCase("reserver")) {
                    executerReservation(scanner);
                } else {
                    System.out.println("Commande inconnue. Utilisez 'recherche', 'reserver' ou 'quitter'.");
                }
            }
        }
    }

    private void executerRecherche(Scanner scanner) {
        String ville = lireNonVide(scanner, "Ville : ");
        LocalDate arrivee = lireDate(scanner, "Date arrivee (AAAA-MM-JJ) : ");
        LocalDate depart = lireDateApres(scanner, "Date depart (AAAA-MM-JJ) : ", arrivee);
        int nbPersonnes = lireEntier(scanner, "Nombre de personnes : ", 1);
        int etoilesMin = lireEntier(scanner, "Etoiles minimum (0 si indifferent) : ", 0);
        double prixMax = lireDouble(scanner, "Prix total maximum (0 si indifferent) : ", 0.0);

        List<OffreAgence> offres = serviceRecherche.rechercherOffres(
            ville, arrivee.toString(), depart.toString(), nbPersonnes, etoilesMin, prixMax
        );
        dernieresOffres.clear();
        dernieresOffres.addAll(offres);

        if (offres.isEmpty()) {
            System.out.println("Aucune offre trouvee pour ces criteres.");
            return;
        }
        System.out.println("\nOffres disponibles (" + offres.size() + ") :");
        for (int i = 0; i < offres.size(); i++) {
            OffreAgence o = offres.get(i);
            System.out.printf("  [%d] %s (%d*) - %s | %s | cap. %d | %.2f EUR | ref: %s%n",
                i + 1, o.getNomHotel(), o.getEtoiles(), o.getVille(),
                o.getCategorieChambre(), o.getCapaciteMax(), o.getPrixTotal(), o.getIdentifiantOffre()
            );
        }
    }

    private void executerReservation(Scanner scanner) {
        String urlHotel;
        String idOffre;

        if (!dernieresOffres.isEmpty()) {
            System.out.println("Offres recentes :");
            for (int i = 0; i < dernieresOffres.size(); i++) {
                OffreAgence o = dernieresOffres.get(i);
                System.out.printf("  [%d] %s (%s) - %.2f EUR%n", i + 1, o.getNomHotel(), o.getIdentifiantOffre(), o.getPrixTotal());
            }
            System.out.print("Numero d'offre recente (ou Entree pour saisie manuelle) : ");
            String choix = scanner.nextLine().trim();
            if (!choix.isEmpty()) {
                try {
                    int idx = Integer.parseInt(choix) - 1;
                    if (idx >= 0 && idx < dernieresOffres.size()) {
                        OffreAgence choisie = dernieresOffres.get(idx);
                        urlHotel = choisie.getUrlHotel();
                        idOffre = choisie.getIdentifiantOffre();
                    } else {
                        System.out.println("Indice hors plage.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("Indice invalide.");
                    return;
                }
            } else {
                urlHotel = lireNonVide(scanner, "URL hotel (ex: http://localhost:8091/hotel) : ");
                idOffre = lireNonVide(scanner, "Identifiant offre ou chambre : ");
            }
        } else {
            urlHotel = lireNonVide(scanner, "URL hotel (ex: http://localhost:8091/hotel) : ");
            idOffre = lireNonVide(scanner, "Identifiant offre ou chambre : ");
        }

        LocalDate arrivee = lireDate(scanner, "Date arrivee (AAAA-MM-JJ) : ");
        LocalDate depart = lireDateApres(scanner, "Date depart (AAAA-MM-JJ) : ", arrivee);
        String nomVoyageur = lireNonVide(scanner, "Nom du voyageur : ");
        String prenomVoyageur = lireNonVide(scanner, "Prenom du voyageur : ");
        int nbPersonnes = lireEntier(scanner, "Nombre de personnes : ", 1);

        String numeroCarte = lireNonVide(scanner, "Numero de carte fictif : ");
        int moisExp = lireEntier(scanner, "Mois expiration (1-12) : ", 12);
        int anneeExp = lireEntier(scanner, "Annee expiration (ex: 2028) : ", 2028);
        String cvc = lireNonVide(scanner, "CVC fictif : ");

        String cleGeneree = "CLE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.print("Cle d'idempotence (Entree pour '" + cleGeneree + "') : ");
        String cleSaisie = scanner.nextLine().trim();
        String cleIdempotence = cleSaisie.isEmpty() ? cleGeneree : cleSaisie;

        try {
            ConfirmationAgence conf = serviceRecherche.reserverOffre(
                urlHotel, cleIdempotence, idOffre, arrivee.toString(), depart.toString(),
                nomVoyageur, prenomVoyageur, nbPersonnes, numeroCarte, moisExp, anneeExp, cvc
            );
            System.out.printf("Reservation %s | ref: %s | cle: %s | %s (ch. %s, %s) | %s -> %s | client: %s | %.2f EUR%n",
                conf.getStatut(), conf.getReferenceReservation(), conf.getCleIdempotence(),
                conf.getNomHotel(), conf.getNumeroChambre(), conf.getCategorieChambre(),
                conf.getDateArrivee(), conf.getDateDepart(), conf.getNomClient(), conf.getPrixTotal()
            );
        } catch (RefusReservationClientException ex) {
            System.out.println("[Refus reservation] " + ex.getCodeErreur()
                    + " | agence: " + ex.getIdentifiantAgence()
                    + " | cle: " + ex.getCleIdempotence()
                    + " -> " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("[Erreur technique reservation] " + ex.getMessage());
        }
    }

    private String lireNonVide(Scanner scanner, String invite) {
        while (true) {
            System.out.print(invite);
            String saisie = scanner.nextLine().trim();
            if (!saisie.isEmpty()) {
                return saisie;
            }
            System.out.println("Champ obligatoire, reessayez.");
        }
    }

    private LocalDate lireDate(Scanner scanner, String invite) {
        while (true) {
            System.out.print(invite);
            String saisie = scanner.nextLine().trim();
            try {
                return LocalDate.parse(saisie);
            } catch (DateTimeParseException ex) {
                System.out.println("Date invalide (format attendu AAAA-MM-JJ).");
            }
        }
    }

    private LocalDate lireDateApres(Scanner scanner, String invite, LocalDate debut) {
        while (true) {
            LocalDate fin = lireDate(scanner, invite);
            if (fin.isAfter(debut)) {
                return fin;
            }
            System.out.println("La date de depart doit etre posterieure a la date d'arrivee.");
        }
    }

    private int lireEntier(Scanner scanner, String invite, int defaut) {
        while (true) {
            System.out.print(invite);
            String saisie = scanner.nextLine().trim();
            if (saisie.isEmpty()) {
                return defaut;
            }
            try {
                return Integer.parseInt(saisie);
            } catch (NumberFormatException ex) {
                System.out.println("Valeur entiere invalide, reessayez.");
            }
        }
    }

    private double lireDouble(Scanner scanner, String invite, double defaut) {
        while (true) {
            System.out.print(invite);
            String saisie = scanner.nextLine().trim();
            if (saisie.isEmpty()) {
                return defaut;
            }
            try {
                return Double.parseDouble(saisie.replace(',', '.'));
            } catch (NumberFormatException ex) {
                System.out.println("Valeur numerique invalide, reessayez.");
            }
        }
    }
}
