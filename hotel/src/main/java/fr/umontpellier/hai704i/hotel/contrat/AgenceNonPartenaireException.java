package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.ws.WebFault;

// Exception verifiee annotee @WebFault : expose un element <fault> dans le contrat WSDL.
@WebFault(name = "AgenceNonPartenaireFault", targetNamespace = "http://hotel.hai704i.umontpellier.fr/")
public class AgenceNonPartenaireException extends Exception {

    private final ErreurPartenariat faultInfo;

    public AgenceNonPartenaireException(String message, ErreurPartenariat faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public AgenceNonPartenaireException(String message, ErreurPartenariat faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public ErreurPartenariat getFaultInfo() {
        return faultInfo;
    }
}
