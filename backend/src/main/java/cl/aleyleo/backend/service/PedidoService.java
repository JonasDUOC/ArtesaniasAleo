package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.ItemPedidoDTO;
import cl.aleyleo.backend.dto.PedidoDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.DetallePedido;
import cl.aleyleo.backend.model.Pedido;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.PedidoRepository;
import cl.aleyleo.backend.repository.ProductoRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDateTime;
import java.util.List;

// lógica de pedidos: comprar, historial, seguimiento y cambio de estado
@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EstadisticaService estadisticaService;

    // todo en una transacción: si a un producto le falta stock se hace rollback y no se descuenta nada
    @Transactional
    public ResponseEntity<RespuestaDTO<Pedido>> crear(PedidoDTO dto, Long usuarioId) {
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El pedido debe tener al menos un producto"));
        }
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El usuario no existe"));
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(Pedido.ESTADOS.get(0)); // CONFIRMACION_PAGO
        int total = 0;

        for (ItemPedidoDTO item : dto.getItems()) {
            if (item.getProductoId() == null || item.getCantidad() == null || item.getCantidad() <= 0) {
                return cancelar(HttpStatus.BAD_REQUEST, "Cada producto necesita productoId y una cantidad mayor a 0");
            }
            Producto producto = productoRepository.findById(item.getProductoId()).orElse(null);
            if (producto == null || !producto.getEstado().equals("activo")) {
                return cancelar(HttpStatus.NOT_FOUND, "El producto " + item.getProductoId() + " no existe");
            }
            if (producto.getStock() < item.getCantidad()) {
                return cancelar(HttpStatus.BAD_REQUEST, "Stock insuficiente para " + producto.getTitulo()
                        + ": quedan " + producto.getStock());
            }
            // Se descuenta el stock. Dentro de la transacción, JPA guarda este cambio al terminar
            producto.setStock(producto.getStock() - item.getCantidad());

            DetallePedido detalle = new DetallePedido();
            detalle.setPedido(pedido);
            detalle.setProducto(producto);
            detalle.setTitulo(producto.getTitulo());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio()); // el precio sale de la BD, no de la app
            detalle.setSubtotal(producto.getPrecio() * item.getCantidad());
            pedido.getDetalles().add(detalle);
            total += detalle.getSubtotal();
        }
        pedido.setTotal(total);
        Pedido guardado = pedidoRepository.save(pedido);
        estadisticaService.sumarVenta(); // dentro de la misma transacción que el pedido
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaDTO.ok("Pedido creado", guardado));
    }

    // Historial del usuario que inició sesión (CU-21)
    public ResponseEntity<RespuestaDTO<List<Pedido>>> listarDelUsuario(Long usuarioId) {
        List<Pedido> pedidos = pedidoRepository.findByUsuario_IdOrderByFechaDesc(usuarioId);
        return ResponseEntity.ok(RespuestaDTO.ok("Pedidos encontrados: " + pedidos.size(), pedidos));
    }

    // Todos los pedidos (administración)
    public ResponseEntity<RespuestaDTO<List<Pedido>>> listarTodos() {
        List<Pedido> pedidos = pedidoRepository.findAllByOrderByFechaDesc();
        return ResponseEntity.ok(RespuestaDTO.ok("Pedidos encontrados: " + pedidos.size(), pedidos));
    }

    // Seguimiento (CU-22). Un cliente solo puede ver sus pedidos; la administradora, todos
    public ResponseEntity<RespuestaDTO<Pedido>> buscarPorId(Long id, Long usuarioSesion, String rolSesion) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        if (pedido == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El pedido no existe"));
        }
        if (!pedido.getUsuarioId().equals(usuarioSesion) && !"admin".equals(rolSesion)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(RespuestaDTO.error("No puede ver pedidos de otro usuario"));
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Pedido encontrado", pedido));
    }

    // Solo se puede pasar al estado siguiente: CONFIRMACION_PAGO -> EN_PREPARACION -> ENVIADO
    @Transactional
    public ResponseEntity<RespuestaDTO<Pedido>> cambiarEstado(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        if (pedido == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El pedido no existe"));
        }
        int actual = Pedido.ESTADOS.indexOf(pedido.getEstado());
        if (actual == Pedido.ESTADOS.size() - 1) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El pedido ya fue enviado"));
        }
        String siguiente = Pedido.ESTADOS.get(actual + 1);
        if (!siguiente.equals(nuevoEstado)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error(
                    "El pedido está en " + pedido.getEstado() + " y solo puede pasar a " + siguiente));
        }
        pedido.setEstado(nuevoEstado);
        return ResponseEntity.ok(RespuestaDTO.ok("Estado actualizado", pedidoRepository.save(pedido)));
    }

    // Marca la transacción para deshacerse (rollback): el stock ya descontado en el ciclo vuelve atrás
    private ResponseEntity<RespuestaDTO<Pedido>> cancelar(HttpStatus codigo, String mensaje) {
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        return ResponseEntity.status(codigo).body(RespuestaDTO.error(mensaje));
    }
}
