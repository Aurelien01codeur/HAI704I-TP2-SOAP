package fr.umontpellier.hai704i.agence.client;

public class RefusReservationClientException extends Exception {

    private final String codeErreur;
    private final String identifiantAgence;
    private final String cleIdempotence;

    public RefusReservationClientException(String codeErreur, String identifiantAgence,
                                           String cleIdempotence, String message) {
        super(message);
        this.codeErreur = codeErreur;
        this.identifiantAgence = identifiantAgence;
        this.cleIdempotence = cleIdempotence;
    }

    public String getCodeErreur() {
        return codeErreur;
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }
}
