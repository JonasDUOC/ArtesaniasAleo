package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.ProductoDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/producto")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    // @RequestParam(required = false): los filtros van en la URL y se pueden omitir
    @GetMapping
    public ResponseEntity<RespuestaDTO<List<Producto>>> listar(
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String orden,
            @RequestParam(defaultValue = "false") boolean incluirInactivos,
            @RequestAttribute(value = "rol", required = false) String rolSesion) {
        // Aunque la ruta es pública, los inactivos solo se entregan si el token es de la administradora
        boolean verInactivos = incluirInactivos && "admin".equals(rolSesion);
        return productoService.listar(nombre, categoriaId, orden, verInactivos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Producto>> buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<RespuestaDTO<Producto>> guardar(@RequestBody ProductoDTO dto) {
        return productoService.guardar(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Producto>> actualizar(@PathVariable Long id, @RequestBody ProductoDTO dto) {
        return productoService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Void>> eliminar(@PathVariable Long id) {
        return productoService.eliminar(id);
    }
}
