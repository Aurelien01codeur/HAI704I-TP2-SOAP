package fr.umontpellier.hai704i.agence.cli;

import fr.umontpellier.hai704i.agence.metier.OffreAgence;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.util.List;
import java.util.Scanner;

public class ConsoleAgence {

    private final String identifiantAgence;
    private final ServiceRechercheAgence serviceRecherche;

    public ConsoleAgence(String identifiantAgence, ServiceRechercheAgence serviceRecherche) {
        this.identifiantAgence = identifiantAgence;
        this.serviceRecherche = serviceRecherche;
    }

    public void demarrer() {
        System.out.println("=== Console Agence (" + identifiantAgence + ") ===");
        System.out.println("Commandes : 'recherche' | 'quitter'");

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
                } else {
                    System.out.println("Commande inconnue. Utilisez 'recherche' ou 'quitter'.");
                }
            }
        }
    }

    private void executerRecherche(Scanner scanner) {
        System.out.print("Ville : ");
        String ville = scanner.nextLine().trim();

        System.out.print("Date arrivee (AAAA-MM-JJ) : ");
        String dateArrivee = scanner.nextLine().trim();

        System.out.print("Date depart (AAAA-MM-JJ) : ");
        String dateDepart = scanner.nextLine().trim();

        int nbPersonnes = lireEntier(scanner, "Nombre de personnes : ", 1);
        int etoilesMin = lireEntier(scanner, "Etoiles minimum (0 si indifferent) : ", 0);
        double prixMax = lireDouble(scanner, "Prix total maximum (0 si indifferent) : ", 0.0);

        List<OffreAgence> offres = serviceRecherche.rechercherOffres(
            ville, dateArrivee, dateDepart, nbPersonnes, etoilesMin, prixMax
        );

        if (offres.isEmpty()) {
            System.out.println("Aucune offre trouvee pour ces criteres.");
            return;
        }
        System.out.println("\nOffres disponibles (" + offres.size() + ") :");
        for (int i = 0; i < offres.size(); i++) {
            OffreAgence o = offres.get(i);
            System.out.printf("  [%d] %s (%d*) - %s | %s | cap. %d | %.2f EUR | ref: %s%n",
                i + 1,
                o.getNomHotel(),
                o.getEtoiles(),
                o.getVille(),
                o.getCategorieChambre(),
                o.getCapaciteMax(),
                o.getPrixTotal(),
                o.getIdentifiantOffre()
            );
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
