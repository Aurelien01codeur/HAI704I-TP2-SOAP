package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlMimeType;
import java.util.List;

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

    @WebMethod(operationName = "recupererPhotoChambre")
    @WebResult(name = "photoChambre")
    @XmlMimeType("image/png")
    byte[] recupererPhotoChambre(@WebParam(name = "identifiantAgence") String identifiantAgence,
                                 @WebParam(name = "numeroChambre") String numeroChambre)
            throws AgenceNonPartenaireException;
}
