package fr.umontpellier.hai704i.agence;

import fr.umontpellier.hai704i.agence.cli.ConsoleAgence;
import fr.umontpellier.hai704i.agence.client.ClientSoapHotel;
import fr.umontpellier.hai704i.agence.metier.ServiceRechercheAgence;
import java.util.ArrayList;
import java.util.List;

// Arguments optionnels : [identifiantAgence] [urlHotel1] [urlHotel2 ...]
public class LancerAgence {

    public static void main(String[] args) {
        String identifiantAgence = (args.length > 0 && !args[0].isBlank())
                ? args[0].trim()
                : "AGENCE_SOLEIL";

        List<String> urls = new ArrayList<>();
        if (args.length > 1) {
            for (int i = 1; i < args.length; i++) {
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

        ServiceRechercheAgence serviceRecherche = new ServiceRechercheAgence(identifiantAgence, clients);
        new ConsoleAgence(identifiantAgence, serviceRecherche).demarrer();
    }
}
