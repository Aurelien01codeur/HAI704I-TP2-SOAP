package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import java.util.List;

// Contrat SOAP a gros grain : operations de recherche d'offres et de reservation idempotente.
@WebService(targetNamespace = "http://hotel.hai704i.umontpellier.fr/")
public interface ServiceHotel {

    @WebMethod(operationName = "rechercherOffres")
    @WebResult(name = "offre")
    List<OffreChambre> rechercherOffres(@WebParam(name = "demande") DemandeRechercheOffres demande)
            throws AgenceNonPartenaireException;

    @WebMethod(operationName = "reserverOffre")
    @WebResult(name = "confirmation")
    ConfirmationReservation reserverOffre(@WebParam(name = "demande") DemandeReservation demande)
            throws ReservationRefuseeException;
}
