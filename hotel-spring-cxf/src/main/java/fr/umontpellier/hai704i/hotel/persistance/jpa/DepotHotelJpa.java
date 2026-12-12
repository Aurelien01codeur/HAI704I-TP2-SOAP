package fr.umontpellier.hai704i.hotel.persistance.jpa;

import fr.umontpellier.hai704i.hotel.depot.ChambreDonnee;
import fr.umontpellier.hai704i.hotel.depot.DepotHotel;
import fr.umontpellier.hai704i.hotel.depot.ReservationEnregistree;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@ConditionalOnProperty(name = "hotel.stockage", havingValue = "jpa", matchIfMissing = true)
public class DepotHotelJpa implements DepotHotel {

    private static final String CODE_HOTEL_DEFAUT = "COURANT";
    private static final int ITERATIONS = 65536;
    private static final int LONGUEUR_CLE_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final HotelInfoJpa hotelInfoJpa;
    private final AgencePartenaireJpa agenceJpa;
    private final ChambreJpa chambreJpa;
    private final ReservationJpa reservationJpa;

    public DepotHotelJpa(HotelInfoJpa hotelInfoJpa, AgencePartenaireJpa agenceJpa,
                         ChambreJpa chambreJpa, ReservationJpa reservationJpa) {
        this.hotelInfoJpa = hotelInfoJpa;
        this.agenceJpa = agenceJpa;
        this.chambreJpa = chambreJpa;
        this.reservationJpa = reservationJpa;
    }

    @Transactional
    public void initialiserSiVide(String nomHotel, String ville, int etoiles,
                                   java.util.Map<String, String> secretsAgences,
                                   List<ChambreDonnee> chambresInitiales) {
        if (hotelInfoJpa.count() > 0) {
            return;
        }
        hotelInfoJpa.save(new HotelInfoEntite(CODE_HOTEL_DEFAUT, nomHotel, ville, etoiles));
        int index = 0;
        for (java.util.Map.Entry<String, String> entry : secretsAgences.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                byte[] sel = new byte[16];
                RANDOM.nextBytes(sel);
                byte[] empreinte = deriver(entry.getValue(), sel);
                double coeff = 1.0 + (index * 0.10);
                agenceJpa.save(new AgencePartenaireEntite(
                    entry.getKey().trim(),
                    Base64.getEncoder().encodeToString(sel),
                    Base64.getEncoder().encodeToString(empreinte),
                    coeff
                ));
                index++;
            }
        }
        for (ChambreDonnee c : chambresInitiales) {
            chambreJpa.save(new ChambreEntite(c.getNumero(), c.getCategorie(), c.getCapaciteMax(), c.getPrixNuitDeBase()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public String getNomHotel() {
        return hotelInfoJpa.findById(CODE_HOTEL_DEFAUT).map(HotelInfoEntite::getNomHotel).orElse("Hotel");
    }

    @Override
    @Transactional(readOnly = true)
    public String getVille() {
        return hotelInfoJpa.findById(CODE_HOTEL_DEFAUT).map(HotelInfoEntite::getVille).orElse("Montpellier");
    }

    @Override
    @Transactional(readOnly = true)
    public int getEtoiles() {
        return hotelInfoJpa.findById(CODE_HOTEL_DEFAUT).map(HotelInfoEntite::getEtoiles).orElse(3);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estAgencePartenaire(String identifiantAgence) {
        if (identifiantAgence == null || identifiantAgence.isBlank()) {
            return false;
        }
        return agenceJpa.findByIdentifiantAgence(identifiantAgence.trim()).isPresent();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifierSecretAgence(String identifiantAgence, String secretPresente) {
        if (identifiantAgence == null || secretPresente == null) {
            return false;
        }
        Optional<AgencePartenaireEntite> opt = agenceJpa.findByIdentifiantAgence(identifiantAgence.trim());
        if (opt.isEmpty()) {
            return false;
        }
        AgencePartenaireEntite ag = opt.get();
        byte[] sel = Base64.getDecoder().decode(ag.getSelBase64());
        byte[] attendue = Base64.getDecoder().decode(ag.getEmpreinteBase64());
        byte[] calculee = deriver(secretPresente, sel);
        return MessageDigest.isEqual(attendue, calculee);
    }

    @Override
    @Transactional(readOnly = true)
    public double coefficientTarifAgence(String identifiantAgence) {
        if (identifiantAgence == null) {
            return 1.0;
        }
        return agenceJpa.findByIdentifiantAgence(identifiantAgence.trim())
                .map(AgencePartenaireEntite::getCoefficientTarif)
                .orElse(1.0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChambreDonnee> listerChambres() {
        return chambreJpa.findAll().stream().map(DepotHotelJpa::versChambreDonnee).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChambreDonnee> trouverChambreParNumero(String numeroChambre) {
        if (numeroChambre == null) {
            return Optional.empty();
        }
        return chambreJpa.findByNumero(numeroChambre.trim()).map(DepotHotelJpa::versChambreDonnee);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReservationEnregistree> trouverReservationParCle(String identifiantAgence, String cleIdempotence) {
        if (identifiantAgence == null || cleIdempotence == null) {
            return Optional.empty();
        }
        return reservationJpa
                .findByIdentifiantAgenceAndCleIdempotence(identifiantAgence.trim(), cleIdempotence.trim())
                .map(DepotHotelJpa::versReservationEnregistree);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean chambreDisponibleSurPeriode(String numeroChambre, LocalDate arrivee, LocalDate depart) {
        if (numeroChambre == null || arrivee == null || depart == null || !arrivee.isBefore(depart)) {
            return false;
        }
        for (ReservationEntite r : reservationJpa.findByNumeroChambre(numeroChambre.trim())) {
            boolean chevauche = arrivee.isBefore(r.getDateDepart()) && r.getDateArrivee().isBefore(depart);
            if (chevauche) {
                return false;
            }
        }
        return true;
    }

    @Override
    @Transactional
    public void enregistrerReservation(ReservationEnregistree r) {
        reservationJpa.save(versReservationEntite(r));
    }

    private static byte[] deriver(String secret, byte[] sel) {
        try {
            PBEKeySpec spec = new PBEKeySpec(secret.toCharArray(), sel, ITERATIONS, LONGUEUR_CLE_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] res = skf.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return res;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Erreur derivation secret agence", ex);
        }
    }

    private static ChambreDonnee versChambreDonnee(ChambreEntite e) {
        return new ChambreDonnee(e.getNumero(), e.getCategorie(), e.getCapaciteMax(), e.getPrixNuitDeBase());
    }

    private static ReservationEnregistree versReservationEnregistree(ReservationEntite e) {
        return new ReservationEnregistree(
            e.getReferenceReservation(),
            e.getCleIdempotence(),
            e.getIdentifiantAgence(),
            e.getNumeroChambre(),
            e.getCategorieChambre(),
            e.getDateArrivee(),
            e.getDateDepart(),
            e.getNomClient(),
            e.getQuatreDerniersChiffresCarte(),
            e.getPrixTotal(),
            e.getEmpreinteDemande()
        );
    }

    private static ReservationEntite versReservationEntite(ReservationEnregistree r) {
        return new ReservationEntite(
            r.getReferenceReservation(),
            r.getIdentifiantAgence(),
            r.getCleIdempotence(),
            r.getNumeroChambre(),
            r.getCategorieChambre(),
            r.getDateArrivee(),
            r.getDateDepart(),
            r.getNomClient(),
            r.getQuatreDerniersChiffresCarte(),
            r.getPrixTotal(),
            r.getEmpreinteDemande()
        );
    }
}
