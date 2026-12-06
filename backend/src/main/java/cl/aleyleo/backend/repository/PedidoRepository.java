package cl.aleyleo.backend.repository;

import cl.aleyleo.backend.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // historial del cliente. "Usuario_Id" con guion bajo: el id dentro de la relación usuario
    List<Pedido> findByUsuario_IdOrderByFechaDesc(Long usuarioId);

    // Todos los pedidos, los más recientes primero (administración)
    List<Pedido> findAllByOrderByFechaDesc();

    // ¿Algún pedido tiene este producto en su detalle? (para no borrar productos ya vendidos)
    boolean existsByDetalles_Producto_Id(Long productoId);
}
