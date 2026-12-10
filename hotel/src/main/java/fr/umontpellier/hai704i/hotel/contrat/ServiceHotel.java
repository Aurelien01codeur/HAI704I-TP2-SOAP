package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.util.List;

// Contrat SOAP a gros grain : une demande complete en entree, une liste d'offres en sortie.
@WebService(targetNamespace = "http://hotel.hai704i.umontpellier.fr/")
public interface ServiceHotel {

    @WebMethod(operationName = "rechercherOffres")
    @WebResult(name = "offre")
    List<OffreChambre> rechercherOffres(@WebParam(name = "demande") DemandeRechercheOffres demande)
            throws AgenceNonPartenaireException;
}
