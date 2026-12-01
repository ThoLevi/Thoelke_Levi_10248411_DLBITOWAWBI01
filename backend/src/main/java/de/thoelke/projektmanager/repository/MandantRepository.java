package de.thoelke.projektmanager.repository;

import de.thoelke.projektmanager.model.Mandant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MandantRepository extends JpaRepository<Mandant, Long> {
}
