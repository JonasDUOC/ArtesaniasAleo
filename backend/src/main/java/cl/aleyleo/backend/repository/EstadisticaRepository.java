package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.EstadisticaDiaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface EstadisticaRepository extends JpaRepository<EstadisticaDiaria, Long> {

    // WHERE fecha = ?
    Optional<EstadisticaDiaria> findByFecha(LocalDate fecha);
}
