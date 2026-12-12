package fr.umontpellier.hai704i.agence.gui;

import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.metier.ConfirmationAgence;
import fr.umontpellier.hai704i.agence.metier.OffreAgence;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.awt.GraphicsEnvironment;
import java.util.List;
import javax.swing.SwingUtilities;

public class VerificationAgenceSwingTest {

    public static void main(String[] args) throws Exception {
        String urlTest = (args.length > 0 && !args[0].isBlank()) ? args[0].trim() : "http://localhost:8091/hotel";
        boolean serviceAttenduActif = args.length > 1 && "actif".equalsIgnoreCase(args[1].trim());

        ServiceRechercheAgence service = new ServiceRechercheAgence(
            "AGENCE_SOLEIL",
            "mdp_soleil",
            List.of(new ClientSoapHotel(urlTest))
        );

        if (!"AGENCE_SOLEIL".equals(service.getIdentifiantAgence())) {
            throw new AssertionError("Identifiant agence inattendu : " + service.getIdentifiantAgence());
        }
        if (service.getUrlsHotels().size() != 1 || !urlTest.equals(service.getUrlsHotels().get(0))) {
            throw new AssertionError("URLs hotels inattendues : " + service.getUrlsHotels());
        }

        List<OffreAgence> offres = service.rechercherOffres(
            "Montpellier", "2027-07-01", "2027-07-03", 2, 0, 0.0
        );

        if (!serviceAttenduActif) {
            if (!offres.isEmpty()) {
                throw new AssertionError("Liste attendue vide sur endpoint injoignable");
            }
            System.out.println("Comportement sur endpoint indisponible OK");
        } else {
            if (offres.isEmpty()) {
                throw new AssertionError("Aucune offre retournee par le service actif sur " + urlTest);
            }
            OffreAgence premiereOffre = offres.get(0);
            String cleTest = "CLE-TEST-IDEMP-001";
            ConfirmationAgence c1 = service.reserverOffre(
                premiereOffre.getUrlHotel(), cleTest, premiereOffre.getIdentifiantOffre(),
                "2027-07-01", "2027-07-03", "Martin", "Lucas", 2,
                "4111111111111111", 12, 2028, "123"
            );
            ConfirmationAgence c2 = service.reserverOffre(
                premiereOffre.getUrlHotel(), cleTest, premiereOffre.getIdentifiantOffre(),
                "2027-07-01", "2027-07-03", "Martin", "Lucas", 2,
                "4111111111111111", 12, 2028, "123"
            );
            if (!c1.getReferenceReservation().equals(c2.getReferenceReservation())) {
                throw new AssertionError("Idempotence non respectee : " + c1.getReferenceReservation() + " vs " + c2.getReferenceReservation());
            }

            byte[] photoSansMtom = service.recupererPhotoChambre(premiereOffre.getUrlHotel(), "101", false);
            byte[] photoAvecMtom = service.recupererPhotoChambre(premiereOffre.getUrlHotel(), "101", true);
            if (photoSansMtom.length == 0 || photoSansMtom.length != photoAvecMtom.length) {
                throw new AssertionError("Tailles photo incoherentes : " + photoSansMtom.length + " vs " + photoAvecMtom.length);
            }
            System.out.println("Flux complet OK : " + offres.size() + " offre(s), ref=" + c1.getReferenceReservation()
                    + ", photo=" + photoAvecMtom.length + " octets");
        }

        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeAndWait(() -> {
                FenetreAgenceSwing fenetre = new FenetreAgenceSwing(service);
                if (!fenetre.getTitle().contains("AGENCE_SOLEIL")) {
                    throw new AssertionError("Titre fenetre incorrect : " + fenetre.getTitle());
                }
                fenetre.dispose();
            });
            System.out.println("Instanciation et fermeture FenetreAgenceSwing OK (mode graphique)");
        } else {
            System.out.println("Environnement headless detecte : test Swing ignore proprement");
        }

        System.out.println("VerificationAgenceSwingTest : SUCCES");
    }
}
