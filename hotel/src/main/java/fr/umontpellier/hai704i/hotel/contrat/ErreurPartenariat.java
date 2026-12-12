package fr.umontpellier.hai704i.hotel.contrat;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"codeErreur", "identifiantAgence", "messageDetail"})
public class ErreurPartenariat {

    private String codeErreur;
    private String identifiantAgence;
    private String messageDetail;

    public ErreurPartenariat() {
    }

    public ErreurPartenariat(String codeErreur, String identifiantAgence, String messageDetail) {
        this.codeErreur = codeErreur;
        this.identifiantAgence = identifiantAgence;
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

    public String getMessageDetail() {
        return messageDetail;
    }

    public void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }
}
