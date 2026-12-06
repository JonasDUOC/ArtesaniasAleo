package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Producto;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // buscar por nombre; Sort permite ordenar por precio
    List<Producto> findByTituloContainingIgnoreCase(String titulo, Sort sort);

    // buscar por nombre dentro de una categoría
    List<Producto> findByTituloContainingIgnoreCaseAndCategoriaId(String titulo, Long categoriaId, Sort sort);

    // Para no borrar una categoría que todavía tiene productos
    boolean existsByCategoriaId(Long categoriaId);
}
