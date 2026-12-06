package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.DetallePedido;
import cl.aleyleo.backend.model.EstadisticaDiaria;
import cl.aleyleo.backend.model.Pedido;
import cl.aleyleo.backend.model.Producto;
import cl.aleyleo.backend.repository.EstadisticaRepository;
import cl.aleyleo.backend.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// resumen de la admin: ventas y visitas por día
@Service
public class EstadisticaService {

    private static final int DIAS = 7;

    // Datos ficticios de los 6 días anteriores a hoy (del más antiguo al de ayer)
    private static final int[] VENTAS_DEMO = {3, 5, 2, 6, 4, 7};
    private static final int[] VISITAS_DEMO = {18, 25, 14, 31, 22, 35};

    @Autowired
    private EstadisticaRepository estadisticaRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    // Últimos 7 días, terminando hoy. Un día sin fila vale 0
    public ResponseEntity<RespuestaDTO<List<EstadisticaDiaria>>> ultimosDias() {
        LocalDate hoy = LocalDate.now();
        List<EstadisticaDiaria> dias = new ArrayList<>();
        for (int atras = DIAS - 1; atras >= 0; atras--) {
            LocalDate fecha = hoy.minusDays(atras);
            dias.add(estadisticaRepository.findByFecha(fecha).orElse(new EstadisticaDiaria(fecha, 0, 0)));
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Resumen de los últimos días", dias));
    }

    @Transactional
    public void sumarVisita() {
        EstadisticaDiaria hoy = deHoy();
        hoy.setVisitas(hoy.getVisitas() + 1);
        estadisticaRepository.save(hoy);
    }

    @Transactional
    public void sumarVenta() {
        EstadisticaDiaria hoy = deHoy();
        hoy.setVentas(hoy.getVentas() + 1);
        estadisticaRepository.save(hoy);
    }

    // restaurar la demo: borra los pedidos, devuelve el stock y regenera las estadísticas (@Transactional: todo o nada)
    @Transactional
    public ResponseEntity<RespuestaDTO<Void>> restaurar() {
        List<Pedido> pedidos = pedidoRepository.findAll();
        for (Pedido pedido : pedidos) {
            for (DetallePedido detalle : pedido.getDetalles()) {
                Producto producto = detalle.getProducto();
                producto.setStock(producto.getStock() + detalle.getCantidad());
            }
        }
        pedidoRepository.deleteAll(pedidos); // los detalles se borran por el cascade
        estadisticaRepository.deleteAllInBatch(); // se borra ya, antes de volver a insertar las fechas
        crearDatosDemo();
        return ResponseEntity.ok(RespuestaDTO.ok("Datos de demostración restaurados", null));
    }

    // Se llama al arrancar el backend (DatosIniciales) y al restaurar
    @Transactional
    public void crearDatosDemo() {
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < VENTAS_DEMO.length; i++) {
            LocalDate fecha = hoy.minusDays(VENTAS_DEMO.length - i);
            estadisticaRepository.save(new EstadisticaDiaria(fecha, VENTAS_DEMO[i], VISITAS_DEMO[i]));
        }
    }

    public boolean sinDatos() {
        return estadisticaRepository.count() == 0;
    }

    private EstadisticaDiaria deHoy() {
        LocalDate hoy = LocalDate.now();
        return estadisticaRepository.findByFecha(hoy).orElseGet(() -> new EstadisticaDiaria(hoy, 0, 0));
    }
}
