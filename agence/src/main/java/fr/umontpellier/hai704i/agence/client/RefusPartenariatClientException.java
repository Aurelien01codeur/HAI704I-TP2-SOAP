package fr.umontpellier.hai704i.agence.client;

public class RefusPartenariatClientException extends Exception {

    private final String codeErreur;
    private final String identifiantAgence;

    public RefusPartenariatClientException(String codeErreur, String identifiantAgence, String message) {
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
