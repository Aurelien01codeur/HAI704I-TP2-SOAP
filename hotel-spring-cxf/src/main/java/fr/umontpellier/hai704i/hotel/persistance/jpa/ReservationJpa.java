package fr.umontpellier.hai704i.hotel.persistance.jpa;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationJpa extends JpaRepository<ReservationEntite, Long> {
    Optional<ReservationEntite> findByIdentifiantAgenceAndCleIdempotence(String identifiantAgence, String cleIdempotence);
    List<ReservationEntite> findByNumeroChambre(String numeroChambre);
}
