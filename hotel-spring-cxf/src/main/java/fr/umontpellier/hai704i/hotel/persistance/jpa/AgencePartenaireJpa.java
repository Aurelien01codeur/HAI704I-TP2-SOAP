package fr.umontpellier.hai704i.hotel.persistance.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgencePartenaireJpa extends JpaRepository<AgencePartenaireEntite, Long> {
    Optional<AgencePartenaireEntite> findByIdentifiantAgence(String identifiantAgence);
}
