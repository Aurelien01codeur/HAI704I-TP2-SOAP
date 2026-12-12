package fr.umontpellier.hai704i.hotel.persistance.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelInfoJpa extends JpaRepository<HotelInfoEntite, String> {
}
