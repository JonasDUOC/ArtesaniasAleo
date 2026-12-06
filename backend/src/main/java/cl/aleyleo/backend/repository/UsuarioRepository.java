package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // WHERE correo = ? (para el login)
    Optional<Usuario> findByCorreo(String correo);

    // Para no registrar dos veces el mismo correo
    boolean existsByCorreo(String correo);

    // Para cambiar el correo: ¿lo usa OTRO usuario (id distinto)?
    boolean existsByCorreoAndIdNot(String correo, Long id);
}
