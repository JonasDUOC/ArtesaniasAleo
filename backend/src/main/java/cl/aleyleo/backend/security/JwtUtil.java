package cl.aleyleo.backend.security;

import cl.aleyleo.backend.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// crea y valida los JWT (encabezado, datos y firma). Si alguien cambia los datos, la firma ya no calza
@Component
public class JwtUtil {

    private final SecretKey clave;
    private final long duracionMs;

    // Los valores se leen de application.properties (jwt.secreto y jwt.horas)
    public JwtUtil(@Value("${jwt.secreto}") String secreto, @Value("${jwt.horas}") long horas) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracionMs = horas * 60 * 60 * 1000;
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId())) // a quién pertenece el token (su id)
                .claim("correo", usuario.getCorreo())
                .claim("rol", usuario.getRol())
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracionMs))
                .signWith(clave)
                .compact();
    }

    // Devuelve los datos del token, o null si la firma no coincide o ya expiró
    public Claims validarToken(String token) {
        try {
            return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
