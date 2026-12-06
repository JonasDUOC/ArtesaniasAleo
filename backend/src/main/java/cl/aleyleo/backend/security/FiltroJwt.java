package cl.aleyleo.backend.security;

import cl.aleyleo.backend.model.Usuario;
import cl.aleyleo.backend.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// corre en cada petición, antes de los controllers: lee "Authorization: Bearer <token>"
// y le dice a Spring Security quién es y qué rol tiene (las reglas están en SecurityConfig).
// el rol y el estado se leen de la BD y no del token: un bloqueo o cambio de rol se aplica al tiro
public class FiltroJwt extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;

    public FiltroJwt(JwtUtil jwtUtil, UsuarioRepository usuarioRepository) {
        this.jwtUtil = jwtUtil;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String encabezado = request.getHeader("Authorization");
        if (encabezado != null && encabezado.startsWith("Bearer ")) {
            Claims datos = jwtUtil.validarToken(encabezado.substring(7));
            Usuario usuario = buscarUsuario(datos);
            // Sin usuario (token inválido, cuenta borrada o bloqueada) la petición sigue como anónima
            if (usuario != null) {
                Long usuarioId = usuario.getId();
                String rol = usuario.getRol();
                // ROLE_ADMIN o ROLE_CLIENTE: Spring Security usa el prefijo ROLE_ para hasRole("ADMIN")
                var autoridades = List.of(new SimpleGrantedAuthority("ROLE_" + rol.toUpperCase()));
                var autenticacion = new UsernamePasswordAuthenticationToken(usuarioId, null, autoridades);
                SecurityContextHolder.getContext().setAuthentication(autenticacion);

                // El controller puede leer quién hizo la petición con @RequestAttribute
                request.setAttribute("usuarioId", usuarioId);
                request.setAttribute("rol", rol);
            }
        }
        // Si no hay token o no es válido, la petición sigue sin usuario:
        // SecurityConfig decide si la ruta es pública o responde 401
        chain.doFilter(request, response);
    }

    // El "subject" del token es el id del usuario. Devuelve null si el token no sirve,
    // si el usuario ya no existe o si su cuenta está bloqueada
    private Usuario buscarUsuario(Claims datos) {
        if (datos == null) {
            return null;
        }
        try {
            Usuario usuario = usuarioRepository.findById(Long.valueOf(datos.getSubject())).orElse(null);
            return usuario != null && usuario.getEstado().equals("activo") ? usuario : null;
        } catch (NumberFormatException e) {
            return null; // token antiguo, de cuando los id eran texto
        }
    }
}
