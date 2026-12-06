package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.ProductoDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.Categoria;
import cl.aleyleo.backend.model.ImagenProducto;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.repository.CategoriaRepository;
import cl.aleyleo.backend.repository.PedidoRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// lógica de los productos
@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ImagenService imagenService;

    // los filtros son opcionales: GET /producto?nombre=jarro&categoriaId=1&orden=asc
    // los inactivos solo los ve la admin
    public ResponseEntity<RespuestaDTO<List<Producto>>> listar(String nombre, Long categoriaId, String orden, boolean incluirInactivos) {
        String texto = nombre == null ? "" : nombre.trim();
        Sort sort = Sort.by("titulo");
        if ("asc".equalsIgnoreCase(orden)) {
            sort = Sort.by("precio").ascending();
        } else if ("desc".equalsIgnoreCase(orden)) {
            sort = Sort.by("precio").descending();
        }
        List<Producto> productos;
        if (categoriaId == null) {
            productos = productoRepository.findByTituloContainingIgnoreCase(texto, sort);
        } else {
            productos = productoRepository.findByTituloContainingIgnoreCaseAndCategoriaId(texto, categoriaId, sort);
        }
        // El catálogo solo muestra los productos activos
        if (!incluirInactivos) {
            productos = productos.stream().filter(producto -> producto.getEstado().equals("activo")).toList();
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Productos encontrados: " + productos.size(), productos));
    }

    public ResponseEntity<RespuestaDTO<Producto>> buscarPorId(Long id) {
        return productoRepository.findById(id)
                .map(producto -> ResponseEntity.ok(RespuestaDTO.ok("Producto encontrado", producto)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El producto no existe")));
    }

    @Transactional
    public ResponseEntity<RespuestaDTO<Producto>> guardar(ProductoDTO dto) {
        String error = validar(dto);
        if (error != null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error(error));
        }
        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId()).orElse(null);
        if (categoria == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("La categoría no existe"));
        }
        Producto producto = new Producto(); // sin id: lo asigna la base de datos al guardar
        copiarDatos(dto, producto, categoria);
        Producto guardado = productoRepository.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaDTO.ok("Producto creado", guardado));
    }

    @Transactional
    public ResponseEntity<RespuestaDTO<Producto>> actualizar(Long id, ProductoDTO dto) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El producto no existe"));
        }
        String error = validar(dto);
        if (error != null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error(error));
        }
        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId()).orElse(null);
        if (categoria == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("La categoría no existe"));
        }
        // Fotos que tenía antes: las que ya no vengan en el DTO se borran también de la carpeta
        List<String> anteriores = producto.getImagenes().stream().map(ImagenProducto::getUrl).toList();
        copiarDatos(dto, producto, categoria);
        Producto guardado = productoRepository.save(producto);
        List<String> actuales = guardado.getImagenes().stream().map(ImagenProducto::getUrl).toList();
        anteriores.stream().filter(url -> !actuales.contains(url)).forEach(imagenService::borrar);
        return ResponseEntity.ok(RespuestaDTO.ok("Producto actualizado", guardado));
    }

    // un producto ya vendido no se borra (se perdería el historial): queda inactivo.
    // si no tiene ventas, se borra con sus fotos
    @Transactional
    public ResponseEntity<RespuestaDTO<Void>> eliminar(Long id) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El producto no existe"));
        }
        if (pedidoRepository.existsByDetalles_Producto_Id(id)) {
            producto.setEstado("inactivo");
            productoRepository.save(producto);
            return ResponseEntity.ok(RespuestaDTO.ok("El producto tiene ventas: quedó inactivo", null));
        }
        List<String> fotos = producto.getImagenes().stream().map(ImagenProducto::getUrl).toList();
        productoRepository.delete(producto); // sus filas de imagen_producto se borran solas por el cascade
        fotos.forEach(imagenService::borrar);
        return ResponseEntity.ok(RespuestaDTO.ok("Producto eliminado", null));
    }

    // Reglas del producto. Devuelve el mensaje de error, o null si todo está bien
    private String validar(ProductoDTO dto) {
        if (dto.getTitulo() == null || dto.getTitulo().isBlank()) {
            return "El título es obligatorio";
        }
        if (dto.getCategoriaId() == null) {
            return "La categoría es obligatoria";
        }
        if (dto.getPrecio() == null || dto.getPrecio() <= 0) {
            return "El precio debe ser mayor a 0";
        }
        if (dto.getStock() == null || dto.getStock() < 0) {
            return "El stock no puede ser negativo";
        }
        if (dto.getEstado() != null && !dto.getEstado().equals("activo") && !dto.getEstado().equals("inactivo")) {
            return "El estado debe ser activo o inactivo";
        }
        return null;
    }

    private void copiarDatos(ProductoDTO dto, Producto producto, Categoria categoria) {
        producto.setCategoria(categoria);
        producto.setTitulo(dto.getTitulo().trim());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());
        producto.setEstado(dto.getEstado() == null ? "activo" : dto.getEstado());
        // Se reemplazan las imágenes: orphanRemoval borra de la tabla las que ya no están
        producto.getImagenes().clear();
        List<String> urls = dto.getImagenes() == null ? List.of() : dto.getImagenes();
        for (int i = 0; i < urls.size(); i++) {
            ImagenProducto imagen = new ImagenProducto();
            imagen.setUrl(urls.get(i));
            imagen.setOrden(i);
            imagen.setProducto(producto);
            producto.getImagenes().add(imagen);
        }
    }
}
