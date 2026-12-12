package fr.umontpellier.hai704i.hotel.persistance.jpa;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChambreJpa extends JpaRepository<ChambreEntite, Long> {
    Optional<ChambreEntite> findByNumero(String numero);
}
