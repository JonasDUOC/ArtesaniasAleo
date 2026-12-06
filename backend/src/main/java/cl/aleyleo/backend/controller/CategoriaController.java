package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.service.CategoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// el controller solo recibe la petición y llama al service; la lógica está en el service
@RestController
@RequestMapping("/categoria")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping
    public ResponseEntity<RespuestaDTO<List<Categoria>>> listar() {
        return categoriaService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Categoria>> buscarPorId(@PathVariable Long id) {
        return categoriaService.buscarPorId(id);
    }

    // @RequestBody: el JSON que envía Postman (o la app) se convierte en un objeto Categoria
    @PostMapping
    public ResponseEntity<RespuestaDTO<Categoria>> guardar(@RequestBody Categoria categoria) {
        return categoriaService.guardar(categoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Categoria>> actualizar(@PathVariable Long id, @RequestBody Categoria categoria) {
        return categoriaService.actualizar(id, categoria);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Void>> eliminar(@PathVariable Long id) {
        return categoriaService.eliminar(id);
    }
}
