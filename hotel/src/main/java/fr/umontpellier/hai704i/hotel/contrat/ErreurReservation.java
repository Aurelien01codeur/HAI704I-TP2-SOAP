package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"codeErreur", "identifiantAgence", "cleIdempotence", "messageDetail"})
public class ErreurReservation {

    private String codeErreur;
    private String identifiantAgence;
    private String cleIdempotence;
    private String messageDetail;

    public ErreurReservation() {
    }

    public ErreurReservation(String codeErreur, String identifiantAgence, String cleIdempotence, String messageDetail) {
        this.codeErreur = codeErreur;
        this.identifiantAgence = identifiantAgence;
        this.cleIdempotence = cleIdempotence;
        this.messageDetail = messageDetail;
    }

    public String getCodeErreur() {
        return codeErreur;
    }

    public void setCodeErreur(String codeErreur) {
        this.codeErreur = codeErreur;
    }

    public String getIdentifiantAgence() {
        return identifiantAgence;
    }

    public void setIdentifiantAgence(String identifiantAgence) {
        this.identifiantAgence = identifiantAgence;
    }

    public String getCleIdempotence() {
        return cleIdempotence;
    }

    public void setCleIdempotence(String cleIdempotence) {
        this.cleIdempotence = cleIdempotence;
    }

    public String getMessageDetail() {
        return messageDetail;
    }

    public void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }
}
