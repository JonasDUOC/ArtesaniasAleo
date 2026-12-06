package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.model.EstadisticaDiaria;
import cl.aleyleo.backend.service.EstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/estadistica")
public class EstadisticaController {

    @Autowired
    private EstadisticaService estadisticaService;

    // Público: la app avisa que se abrió. Si viene el token de un admin, no se cuenta
    @PostMapping("/visita")
    public ResponseEntity<RespuestaDTO<Void>> registrarVisita(
            @RequestAttribute(name = "rol", required = false) String rol) {
        if (!"admin".equals(rol)) {
            estadisticaService.sumarVisita();
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Visita recibida", null));
    }

    // Solo admin (SecurityConfig)
    @GetMapping
    public ResponseEntity<RespuestaDTO<List<EstadisticaDiaria>>> ultimosDias() {
        return estadisticaService.ultimosDias();
    }

    // Solo admin (SecurityConfig)
    @PostMapping("/restaurar")
    public ResponseEntity<RespuestaDTO<Void>> restaurar() {
        return estadisticaService.restaurar();
    }
}
