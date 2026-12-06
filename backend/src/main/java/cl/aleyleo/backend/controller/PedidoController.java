package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.EstadoDTO;
import cl.aleyleo.backend.dto.PedidoDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.Pedido;
import cl.aleyleo.backend.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// todas las rutas exigen token
@RestController
@RequestMapping("/pedido")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    // El pedido queda a nombre del usuario del token, no de uno enviado en el JSON
    @PostMapping
    public ResponseEntity<RespuestaDTO<Pedido>> crear(@RequestBody PedidoDTO dto,
                                                     @RequestAttribute("usuarioId") Long usuarioId) {
        return pedidoService.crear(dto, usuarioId);
    }

    @GetMapping("/mis-pedidos")
    public ResponseEntity<RespuestaDTO<List<Pedido>>> misPedidos(@RequestAttribute("usuarioId") Long usuarioId) {
        return pedidoService.listarDelUsuario(usuarioId);
    }

    // solo admin (lo revisa SecurityConfig)
    @GetMapping
    public ResponseEntity<RespuestaDTO<List<Pedido>>> listarTodos() {
        return pedidoService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RespuestaDTO<Pedido>> buscarPorId(@PathVariable Long id,
                                                           @RequestAttribute("usuarioId") Long usuarioSesion,
                                                           @RequestAttribute("rol") String rolSesion) {
        return pedidoService.buscarPorId(id, usuarioSesion, rolSesion);
    }

    // solo admin (lo revisa SecurityConfig)
    @PutMapping("/{id}/estado")
    public ResponseEntity<RespuestaDTO<Pedido>> cambiarEstado(@PathVariable Long id, @RequestBody EstadoDTO dto) {
        return pedidoService.cambiarEstado(id, dto.getEstado());
    }
}
