package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.PerfilUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PerfilUsuarioRepository extends JpaRepository<PerfilUsuario, Long> {

    // Para no registrar dos veces el mismo RUT
    boolean existsByRut(String rut);

    Optional<PerfilUsuario> findByUsuarioId(Long usuarioId);
}
