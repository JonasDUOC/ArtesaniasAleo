package cl.aleyleo.backend.service;

import cl.aleyleo.backend.dto.AccesoDTO;
import cl.aleyleo.backend.dto.LoginDTO;
import cl.aleyleo.backend.dto.PerfilDTO;
import cl.aleyleo.backend.dto.RecuperarDTO;
import cl.aleyleo.backend.dto.RegistroDTO;
import cl.aleyleo.backend.dto.RespuestaDTO;
import cl.aleyleo.backend.dto.SesionDTO;
import cl.aleyleo.backend.dto.UsuarioDTO;
import cl.aleyleo.backend.model.Direccion;
import cl.aleyleo.backend.model.PerfilUsuario;
import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.DireccionRepository;
import cl.aleyleo.backend.repository.PerfilUsuarioRepository;
import cl.aleyleo.backend.repository.UsuarioRepository;
import cl.aleyleo.backend.security.JwtUtil;
import cl.aleyleo.backend.util.RutUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// lógica de usuarios: registro, login, recuperar contraseña, perfil y gestión
@Service
public class UsuarioService {

    // Mismas reglas que valida la app antes de enviar los datos
    private static final int MIN_CONTRASENA = 6;
    private static final String FORMATO_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    // código de verificación simulado: es fijo, no se manda un correo real
    @Value("${app.codigo-verificacion}")
    private String codigoVerificacion;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilUsuarioRepository perfilRepository;

    @Autowired
    private DireccionRepository direccionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    // @Transactional: usuario, perfil y dirección se guardan juntos; si uno falla, no se guarda ninguno
    @Transactional
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> registrar(RegistroDTO dto) {
        String error = validarRegistro(dto);
        if (error != null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error(error));
        }
        String correo = dto.getCorreo().trim().toLowerCase();
        String rut = RutUtil.normalizar(dto.getRut());
        if (usuarioRepository.existsByCorreo(correo)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El correo ya está registrado"));
        }
        if (perfilRepository.existsByRut(rut)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El RUT ya está registrado"));
        }

        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(dto.getContrasena())); // se guarda cifrada
        usuario.setRol("cliente");
        usuario.setEstado("activo");
        usuario.setFechaRegistro(LocalDateTime.now());
        usuarioRepository.save(usuario);

        PerfilUsuario perfil = new PerfilUsuario();
        perfil.setRut(rut);
        perfil.setNombres(dto.getNombres().trim());
        perfil.setApellido(dto.getApellido().trim());
        perfil.setTelefono(dto.getTelefono());
        perfil.setUsuario(usuario);
        perfilRepository.save(perfil);

        Direccion direccion = new Direccion();
        direccion.setRegion(dto.getRegion());
        direccion.setComuna(dto.getComuna());
        direccion.setCalle(dto.getCalle());
        direccion.setNumero(dto.getNumero());
        direccion.setDepto(dto.getDepto());
        direccion.setUsuario(usuario);
        direccionRepository.save(direccion);

        UsuarioDTO respuesta = new UsuarioDTO(usuario, perfil, List.of(direccion));
        return ResponseEntity.status(HttpStatus.CREATED).body(RespuestaDTO.ok("Usuario registrado", respuesta));
    }

    public ResponseEntity<RespuestaDTO<SesionDTO>> login(LoginDTO dto) {
        if (dto.getCorreo() == null || dto.getContrasena() == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Correo y contraseña son obligatorios"));
        }
        Usuario usuario = usuarioRepository.findByCorreo(dto.getCorreo().trim().toLowerCase()).orElse(null);
        // Mismo mensaje si el correo no existe o la contraseña está mal: no se revela qué correos existen
        if (usuario == null || !passwordEncoder.matches(dto.getContrasena(), usuario.getContrasena())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(RespuestaDTO.error("Correo o contraseña incorrectos"));
        }
        if (usuario.getEstado().equals("bloqueado")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(RespuestaDTO.error("La cuenta está bloqueada"));
        }
        String token = jwtUtil.generarToken(usuario);
        SesionDTO sesion = new SesionDTO(token, usuario.getId(), usuario.getCorreo(), usuario.getRol());
        return ResponseEntity.ok(RespuestaDTO.ok("Sesión iniciada", sesion));
    }

    // Listado para la administradora. Se devuelven DTO para no caer en el bucle usuario -> perfil -> usuario
    @Transactional(readOnly = true)
    public ResponseEntity<RespuestaDTO<List<UsuarioDTO>>> listar() {
        List<UsuarioDTO> usuarios = usuarioRepository.findAll().stream().map(this::aDTO).toList();
        return ResponseEntity.ok(RespuestaDTO.ok("Usuarios encontrados: " + usuarios.size(), usuarios));
    }

    // Un cliente solo puede ver su propio perfil; la administradora puede ver cualquiera
    @Transactional(readOnly = true)
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> buscarPorId(Long id, Long usuarioSesion, String rolSesion) {
        if (!id.equals(usuarioSesion) && !"admin".equals(rolSesion)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(RespuestaDTO.error("No puede ver los datos de otro usuario"));
        }
        return usuarioRepository.findById(id)
                .map(usuario -> ResponseEntity.ok(RespuestaDTO.ok("Usuario encontrado", aDTO(usuario))))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El usuario no existe")));
    }

    // CU-39: cambiar el rol (cliente/admin) o bloquear y desbloquear (activo/bloqueado)
    @Transactional
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> cambiarAcceso(Long id, AccesoDTO dto, Long usuarioSesion) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El usuario no existe"));
        }
        if (dto.getRol() != null && !dto.getRol().equals("cliente") && !dto.getRol().equals("admin")) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El rol debe ser cliente o admin"));
        }
        if (dto.getEstado() != null && !dto.getEstado().equals("activo") && !dto.getEstado().equals("bloqueado")) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El estado debe ser activo o bloqueado"));
        }
        // Quitar el rol de administrador: ni a la cuenta principal ni a uno mismo
        if ("cliente".equals(dto.getRol()) && usuario.getRol().equals("admin")) {
            if (usuario.getCorreo().equals("admin@aleyleo.cl")) {
                return ResponseEntity.badRequest().body(RespuestaDTO.error("No se puede quitar el rol a la cuenta principal"));
            }
            if (id.equals(usuarioSesion)) {
                return ResponseEntity.badRequest().body(RespuestaDTO.error("No puedes quitarte tu propio rol"));
            }
        }
        if (dto.getRol() != null) {
            usuario.setRol(dto.getRol());
        }
        if (dto.getEstado() != null) {
            usuario.setEstado(dto.getEstado());
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Usuario actualizado", aDTO(usuarioRepository.save(usuario))));
    }

    // CU-01: la app pregunta si el correo está libre antes de pedir el código de verificación
    public ResponseEntity<RespuestaDTO<Boolean>> correoDisponible(String correo) {
        boolean disponible = correo != null && !usuarioRepository.existsByCorreo(correo.trim().toLowerCase());
        String mensaje = disponible ? "Correo disponible" : "El correo ya está registrado";
        return ResponseEntity.ok(RespuestaDTO.ok(mensaje, disponible));
    }

    // CU-07: cambia la contraseña de quien olvidó la suya. El código es simulado (ver codigoVerificacion)
    @Transactional
    public ResponseEntity<RespuestaDTO<Void>> recuperarContrasena(RecuperarDTO dto) {
        if (dto.getCorreo() == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El correo es obligatorio"));
        }
        Usuario usuario = usuarioRepository.findByCorreo(dto.getCorreo().trim().toLowerCase()).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("No existe una cuenta con ese correo"));
        }
        if (!codigoVerificacion.equals(dto.getCodigo())) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El código de verificación no es correcto"));
        }
        if (!contrasenaValida(dto.getContrasena())) {
            return ResponseEntity.badRequest().body(
                    RespuestaDTO.error("La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres"));
        }
        usuario.setContrasena(passwordEncoder.encode(dto.getContrasena()));
        usuarioRepository.save(usuario);
        return ResponseEntity.ok(RespuestaDTO.ok("Contraseña actualizada", null));
    }

    // CU-09 y CU-10: editar correo, datos personales y dirección. Se cambia solo lo que venga en el JSON.
    // Primero se valida todo y después se guarda, para no dejar cambios a medias
    @Transactional
    public ResponseEntity<RespuestaDTO<UsuarioDTO>> actualizarPerfil(Long id, PerfilDTO dto, Long usuarioSesion, String rolSesion) {
        if (!id.equals(usuarioSesion) && !"admin".equals(rolSesion)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(RespuestaDTO.error("No puede modificar los datos de otro usuario"));
        }
        Usuario usuario = usuarioRepository.findById(id).orElse(null);
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(RespuestaDTO.error("El usuario no existe"));
        }
        PerfilUsuario perfil = perfilRepository.findByUsuarioId(id).orElse(null);
        boolean cambiaPersonales = dto.getNombres() != null || dto.getApellido() != null || dto.getTelefono() != null;
        boolean cambiaDireccion = dto.getRegion() != null || dto.getComuna() != null || dto.getCalle() != null
                || dto.getNumero() != null || dto.getDepto() != null;

        // 1) Validaciones
        String correo = dto.getCorreo() == null ? null : dto.getCorreo().trim().toLowerCase();
        if (correo != null && !correo.matches(FORMATO_CORREO)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El correo no es válido"));
        }
        if (correo != null && usuarioRepository.existsByCorreoAndIdNot(correo, id)) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El correo ya está registrado"));
        }
        if (cambiaPersonales && perfil == null) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("El usuario no tiene datos personales registrados"));
        }
        if ((dto.getNombres() != null && dto.getNombres().isBlank()) || (dto.getApellido() != null && dto.getApellido().isBlank())) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Nombres y apellido no pueden quedar vacíos"));
        }
        if (cambiaDireccion && (vacio(dto.getRegion()) || vacio(dto.getComuna()) || vacio(dto.getCalle()) || vacio(dto.getNumero()))) {
            return ResponseEntity.badRequest().body(RespuestaDTO.error("Región, comuna, calle y número son obligatorios"));
        }

        // 2) Cambios
        if (correo != null) {
            usuario.setCorreo(correo);
            usuarioRepository.save(usuario);
        }
        if (cambiaPersonales) {
            if (dto.getNombres() != null) {
                perfil.setNombres(dto.getNombres().trim());
            }
            if (dto.getApellido() != null) {
                perfil.setApellido(dto.getApellido().trim());
            }
            if (dto.getTelefono() != null) {
                perfil.setTelefono(dto.getTelefono().trim());
            }
            perfilRepository.save(perfil);
        }
        if (cambiaDireccion) {
            // La app maneja una dirección por usuario: se edita la primera o se crea si no tiene
            List<Direccion> direcciones = direccionRepository.findByUsuarioId(id);
            Direccion direccion = direcciones.isEmpty() ? new Direccion() : direcciones.get(0);
            direccion.setRegion(dto.getRegion());
            direccion.setComuna(dto.getComuna());
            direccion.setCalle(dto.getCalle().trim());
            direccion.setNumero(dto.getNumero().trim());
            direccion.setDepto(dto.getDepto());
            direccion.setUsuario(usuario);
            direccionRepository.save(direccion);
        }
        return ResponseEntity.ok(RespuestaDTO.ok("Datos actualizados", aDTO(usuario)));
    }

    private UsuarioDTO aDTO(Usuario usuario) {
        PerfilUsuario perfil = perfilRepository.findByUsuarioId(usuario.getId()).orElse(null);
        return new UsuarioDTO(usuario, perfil, direccionRepository.findByUsuarioId(usuario.getId()));
    }

    // Reglas del registro. Devuelve el mensaje de error, o null si todo está bien
    private String validarRegistro(RegistroDTO dto) {
        if (dto.getCorreo() == null || !dto.getCorreo().trim().matches(FORMATO_CORREO)) {
            return "El correo no es válido";
        }
        if (!contrasenaValida(dto.getContrasena())) {
            return "La contraseña debe tener al menos " + MIN_CONTRASENA + " caracteres";
        }
        if (RutUtil.normalizar(dto.getRut()) == null) {
            return "El RUT no es válido";
        }
        if (vacio(dto.getNombres()) || vacio(dto.getApellido())) {
            return "Nombres y apellido son obligatorios";
        }
        if (vacio(dto.getRegion()) || vacio(dto.getComuna()) || vacio(dto.getCalle()) || vacio(dto.getNumero())) {
            return "Región, comuna, calle y número son obligatorios";
        }
        return null;
    }

    private boolean contrasenaValida(String contrasena) {
        return contrasena != null && contrasena.length() >= MIN_CONTRASENA;
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
