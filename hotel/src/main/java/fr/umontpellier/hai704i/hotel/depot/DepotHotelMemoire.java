package fr.umontpellier.hai704i.hotel.depot;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DepotHotelMemoire implements DepotHotel {

    private static final int ITERATIONS = 65536;
    private static final int LONGUEUR_CLE_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private record VerificateurSecret(byte[] sel, byte[] empreinte) {
    }

    private final String nomHotel;
    private final String ville;
    private final int etoiles;
    private final Map<String, VerificateurSecret> verificateursAgences;
    private final Map<String, Double> coefficientsAgences;
    private final List<ChambreDonnee> chambres;
    private final Map<String, ReservationEnregistree> reservationsParCle = new ConcurrentHashMap<>();
    private final List<ReservationEnregistree> reservationsActives = new CopyOnWriteArrayList<>();

    public DepotHotelMemoire(String nomHotel, String ville, int etoiles,
                             Map<String, String> secretsAgences, List<ChambreDonnee> chambres) {
        this.nomHotel = nomHotel;
        this.ville = ville;
        this.etoiles = etoiles;
        this.verificateursAgences = construireVerificateurs(secretsAgences);
        this.coefficientsAgences = construireCoefficients(secretsAgences.keySet());
        this.chambres = List.copyOf(chambres);
    }

    public static DepotHotelMemoire jeuParDefaut() {
        return new DepotHotelMemoire(
            "Hotel Languedoc",
            "Montpellier",
            4,
            Map.of(
                "AGENCE_SOLEIL", "mdp_soleil",
                "AGENCE_AZUR", "mdp_azur"
            ),
            List.of(
                new ChambreDonnee("101", "Chambre Standard", 2, 75.0),
                new ChambreDonnee("204", "Chambre Superieure", 3, 110.0),
                new ChambreDonnee("302", "Suite Familiale", 4, 165.0)
            )
        );
    }

    private static Map<String, VerificateurSecret> construireVerificateurs(Map<String, String> secrets) {
        Map<String, VerificateurSecret> map = new ConcurrentHashMap<>();
        for (Map.Entry<String, String> entry : secrets.entrySet()) {
            if (entry.getKey() != null && entry.getValue() != null) {
                byte[] sel = new byte[16];
                RANDOM.nextBytes(sel);
                byte[] empreinte = deriver(entry.getValue(), sel);
                map.put(entry.getKey().trim(), new VerificateurSecret(sel, empreinte));
            }
        }
        return map;
    }

    private static Map<String, Double> construireCoefficients(Iterable<String> agences) {
        Map<String, Double> map = new ConcurrentHashMap<>();
        int index = 0;
        for (String ag : agences) {
            // Tarif distinct selon l'agence partenaire
            map.put(ag.trim(), 1.0 + (index * 0.10));
            index++;
        }
        return map;
    }

    private static byte[] deriver(String secret, byte[] sel) {
        try {
            PBEKeySpec spec = new PBEKeySpec(secret.toCharArray(), sel, ITERATIONS, LONGUEUR_CLE_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] res = skf.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return res;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Erreur derivation secret", ex);
        }
    }

    @Override
    public String getNomHotel() { return nomHotel; }

    @Override
    public String getVille() { return ville; }

    @Override
    public int getEtoiles() { return etoiles; }

    @Override
    public boolean estAgencePartenaire(String identifiantAgence) {
        return identifiantAgence != null && verificateursAgences.containsKey(identifiantAgence.trim());
    }

    @Override
    public boolean verifierSecretAgence(String identifiantAgence, String secretPresente) {
        if (identifiantAgence == null || secretPresente == null) {
            return false;
        }
        VerificateurSecret verif = verificateursAgences.get(identifiantAgence.trim());
        if (verif == null) {
            return false;
        }
        byte[] calculee = deriver(secretPresente, verif.sel());
        boolean ok = MessageDigest.isEqual(verif.empreinte(), calculee);
        Arrays.fill(calculee, (byte) 0);
        return ok;
    }

    @Override
    public double coefficientTarifAgence(String identifiantAgence) {
        if (identifiantAgence == null) {
            return 1.0;
        }
        return coefficientsAgences.getOrDefault(identifiantAgence.trim(), 1.0);
    }

    @Override
    public List<ChambreDonnee> listerChambres() { return chambres; }

    @Override
    public Optional<ChambreDonnee> trouverChambreParNumero(String numeroChambre) {
        if (numeroChambre == null) {
            return Optional.empty();
        }
        return chambres.stream()
                .filter(c -> c.getNumero().equalsIgnoreCase(numeroChambre.trim()))
                .findFirst();
    }

    @Override
    public synchronized Optional<ReservationEnregistree> trouverReservationParCle(String identifiantAgence, String cleIdempotence) {
        if (identifiantAgence == null || cleIdempotence == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(reservationsParCle.get(cleComposite(identifiantAgence.trim(), cleIdempotence.trim())));
    }

    @Override
    public synchronized boolean chambreDisponibleSurPeriode(String numeroChambre, LocalDate arrivee, LocalDate depart) {
        for (ReservationEnregistree r : reservationsActives) {
            if (r.getNumeroChambre().equalsIgnoreCase(numeroChambre)) {
                // Chevauchement si [arrivee, depart) intersecte [r.arrivee, r.depart)
                if (arrivee.isBefore(r.getDateDepart()) && depart.isAfter(r.getDateArrivee())) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public synchronized void enregistrerReservation(ReservationEnregistree reservation) {
        reservationsParCle.put(
            cleComposite(reservation.getIdentifiantAgence(), reservation.getCleIdempotence()),
            reservation
        );
        reservationsActives.add(reservation);
    }

    private String cleComposite(String agence, String cle) {
        return agence + "::" + cle;
    }
}
