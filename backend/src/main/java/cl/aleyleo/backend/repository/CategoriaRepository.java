package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository ya trae save, findAll, findById, deleteById, etc.
// <Categoria, Long>: la entidad y el tipo de su id
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    // Spring arma la consulta a partir del nombre del método
    boolean existsByNombreIgnoreCase(String nombre);

    // Para editar: ¿existe OTRA categoría (id distinto) con ese nombre?
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
