package fr.umontpellier.hai704i.agence;

import fr.umontpellier.hai704i.agence.cli.ConsoleAgence;
import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.gui.FenetreAgenceSwing;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;

// Arguments optionnels : [--cli|--gui] [identifiantAgence] [motDePasse] [urlHotel1] [urlHotel2 ...]
public class LancerAgence {

    public static void main(String[] args) {
        boolean modeCli = false;
        boolean modeGui = false;
        List<String> restants = new ArrayList<>();

        for (String arg : args) {
            if ("--cli".equalsIgnoreCase(arg)) {
                modeCli = true;
            } else if ("--gui".equalsIgnoreCase(arg)) {
                modeGui = true;
            } else {
                restants.add(arg);
            }
        }

        String identifiantAgence = (!restants.isEmpty() && !restants.get(0).isBlank())
                ? restants.get(0).trim()
                : "AGENCE_SOLEIL";
        String motDePasse = (restants.size() > 1 && !restants.get(1).isBlank())
                ? restants.get(1)
                : "mdp_soleil";

        List<String> urls = new ArrayList<>();
        if (restants.size() > 2) {
            for (int i = 2; i < restants.size(); i++) {
                if (!restants.get(i).isBlank()) {
                    urls.add(restants.get(i).trim());
                }
            }
        } else {
            urls.add("http://localhost:8091/hotel");
        }

        List<ClientSoapHotel> clients = urls.stream()
                .map(ClientSoapHotel::new)
                .toList();

        ServiceRechercheAgence serviceRecherche = new ServiceRechercheAgence(identifiantAgence, motDePasse, clients);

        if (modeGui || (!modeCli && !GraphicsEnvironment.isHeadless())) {
            new FenetreAgenceSwing(serviceRecherche).afficher();
        } else {
            new ConsoleAgence(identifiantAgence, serviceRecherche).demarrer();
        }
    }
}
