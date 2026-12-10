package fr.umontpellier.hai704i.agence;

import fr.umontpellier.hai704i.agence.cli.ConsoleAgence;
import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.util.ArrayList;
import java.util.List;

// Arguments optionnels : [identifiantAgence] [motDePasse] [urlHotel1] [urlHotel2 ...]
public class LancerAgence {

    public static void main(String[] args) {
        String identifiantAgence = (args.length > 0 && !args[0].isBlank())
                ? args[0].trim()
                : "AGENCE_SOLEIL";
        String motDePasse = (args.length > 1 && !args[1].isBlank())
                ? args[1]
                : "mdp_soleil";

        List<String> urls = new ArrayList<>();
        if (args.length > 2) {
            for (int i = 2; i < args.length; i++) {
                if (!args[i].isBlank()) {
                    urls.add(args[i].trim());
                }
            }
        } else {
            urls.add("http://localhost:8091/hotel");
        }

        List<ClientSoapHotel> clients = urls.stream()
                .map(ClientSoapHotel::new)
                .toList();

        ServiceRechercheAgence serviceRecherche = new ServiceRechercheAgence(identifiantAgence, motDePasse, clients);
        new ConsoleAgence(identifiantAgence, serviceRecherche).demarrer();
    }
}
