package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.repository.CategoriaRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

// lógica de las categorías
@Service
public class CategoriaService {

    // Spring entrega el repository ya creado (inyección de dependencias)
    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    public ResponseEntity<RespuestaDTO<List<Categoria>>> listar() {
        return ResponseEntity.ok(RespuestaDTO.ok("Categorías encontradas", categoriaRepository.findAll()));
    }

    public ResponseEntity<RespuestaDTO<Categoria>> buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .map(categoria -> ResponseEntity.ok(RespuestaDTO.ok("Categoría encontrada", categoria)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("La categoría no existe")));
    }

    public ResponseEntity<RespuestaDTO<Categoria>> guardar(Categoria categoria) {
        String nombre = categoria.getNombre() == null ? "" : categoria.getNombre().trim();
        if (nombre.isEmpty()) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El nombre es obligatorio"));
        }
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Ya existe una categoría con ese nombre"));
        }
        categoria.setId(null); // el id lo pone la base de datos (AUTO_INCREMENT), no la app
        categoria.setNombre(nombre);
        Categoria guardada = categoriaRepository.save(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaDTO.ok("Categoría creada", guardada));
    }

    public ResponseEntity<RespuestaDTO<Categoria>> actualizar(Long id, Categoria datos) {
        Categoria categoria = categoriaRepository.findById(id).orElse(null);
        if (categoria == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("La categoría no existe"));
        }
        String nombre = datos.getNombre() == null ? "" : datos.getNombre().trim();
        if (nombre.isEmpty()) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El nombre es obligatorio"));
        }
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Ya existe una categoría con ese nombre"));
        }
        categoria.setNombre(nombre);
        return ResponseEntity.ok(RespuestaDTO.ok("Categoría actualizada", categoriaRepository.save(categoria)));
    }

    public ResponseEntity<RespuestaDTO<Void>> eliminar(Long id) {
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("La categoría no existe"));
        }
        // No se elimina una categoría que todavía tiene productos (quedarían sin categoría)
        if (productoRepository.existsByCategoriaId(id)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("No se puede eliminar: la categoría tiene productos"));
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.ok(RespuestaDTO.ok("Categoría eliminada", null));
    }
}
