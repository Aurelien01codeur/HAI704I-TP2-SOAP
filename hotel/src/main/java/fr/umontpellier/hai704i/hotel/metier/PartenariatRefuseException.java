package fr.umontpellier.hai704i.hotel.metier;

// Exception metier pure (sans annotation SOAP) pour signaler un refus de partenariat.
public class PartenariatRefuseException extends Exception {

    private final String codeErreur;
    private final String identifiantAgence;

    public PartenariatRefuseException(String codeErreur, String identifiantAgence, String message) {
        super(message);
        this.codeErreur = codeErreur;
        this.identifiantAgence = identifiantAgence;
    }

    public String getCodeErreur() {
        return codeErreur;
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }
}
