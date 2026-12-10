package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.ws.WebFault;

@WebFault(name = "ReservationRefuseeFault", targetNamespace = "http://hotel.hai704i.umontpellier.fr/")
public class ReservationRefuseeException extends Exception {

    private final ErreurReservation faultInfo;

    public ReservationRefuseeException(String message, ErreurReservation faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public ReservationRefuseeException(String message, ErreurReservation faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public ErreurReservation getFaultInfo() {
        return faultInfo;
    }
}
