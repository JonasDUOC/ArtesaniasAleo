package cl.aleyleo.backend.controller;

import cl.aleyleo.backend.dto.AccesoDTO;
import cl.aleyleo.backend.dto.LoginDTO;
import cl.aleyleo.backend.dto.PerfilDTO;
import cl.aleyleo.backend.dto.RecuperarDTO;
import cl.aleyleo.backend.dto.RegistroDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.dto.SesionDTO;
import cl.aleyleo.backend.dto.UsuarioDTO;
import cl.aleyleo.backend.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/usuario")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // Público: registro de un cliente nuevo
    @PostMapping
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> registrar(@RequestBody RegistroDTO dto) {
        return usuarioService.registrar(dto);
    }

    // Público: devuelve el token JWT
    @PostMapping("/login")
    public ResponseEntity<RespuestaDTO<SesionDTO>> login(@RequestBody LoginDTO dto) {
        return usuarioService.login(dto);
    }

    // Público: ¿el correo está libre? (CU-01, antes de pedir el código de verificación)
    @GetMapping("/disponible")
    public ResponseEntity<RespuestaDTO<Boolean>> correoDisponible(@RequestParam String correo) {
        return usuarioService.correoDisponible(correo);
    }

    // Público: cambiar la contraseña olvidada con el código de verificación (CU-07)
    @PostMapping("/recuperar")
    public ResponseEntity<RespuestaDTO<Void>> recuperarContrasena(@RequestBody RecuperarDTO dto) {
        return usuarioService.recuperarContrasena(dto);
    }

    // Solo admin (lo revisa SecurityConfig)
    @GetMapping
    public ResponseEntity<RespuestaDTO<List<UsuarioDTO>>> listar() {
        return usuarioService.listar();
    }

    // @RequestAttribute: datos del token que dejó el FiltroJwt (quién hizo la petición)
    @GetMapping("/{id}")
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> buscarPorId(@PathVariable Long id,
                                                               @RequestAttribute("usuarioId") Long usuarioSesion,
                                                               @RequestAttribute("rol") String rolSesion) {
        return usuarioService.buscarPorId(id, usuarioSesion, rolSesion);
    }

    // Editar mis datos: correo, datos personales y dirección (CU-09 y CU-10)
    @PutMapping("/{id}")
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> actualizarPerfil(@PathVariable Long id, @RequestBody PerfilDTO dto,
                                                                    @RequestAttribute("usuarioId") Long usuarioSesion,
                                                                    @RequestAttribute("rol") String rolSesion) {
        return usuarioService.actualizarPerfil(id, dto, usuarioSesion, rolSesion);
    }

    // Solo admin: cambiar rol o bloquear (CU-39)
    @PutMapping("/{id}/acceso")
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> cambiarAcceso(@PathVariable Long id, @RequestBody AccesoDTO dto,
                                                                 @RequestAttribute("usuarioId") Long usuarioSesion) {
        return usuarioService.cambiarAcceso(id, dto, usuarioSesion);
    }
}
