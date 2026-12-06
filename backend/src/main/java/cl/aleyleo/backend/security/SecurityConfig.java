package cl.aleyleo.backend.security;

import cl.aleyleo.backend.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

// qué rutas son públicas, cuáles piden sesión y cuáles son solo de admin
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwtUtil, UsuarioRepository usuarioRepository) throws Exception {
        http
                // API con token: sin cookies ni sesión del servidor, así que no hace falta CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(reglas -> reglas
                        // Públicas: registro, login, recuperar contraseña, ver el catálogo y sus fotos
                        .requestMatchers(HttpMethod.POST, "/usuario", "/usuario/login", "/usuario/recuperar").permitAll()
                        .requestMatchers(HttpMethod.GET, "/usuario/disponible").permitAll()
                        .requestMatchers(HttpMethod.GET, "/categoria/**", "/producto/**", "/imagenes/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Pública: contar una visita. El resto de /estadistica es solo del admin
                        .requestMatchers(HttpMethod.POST, "/estadistica/visita").permitAll()
                        .requestMatchers("/estadistica/**").hasRole("ADMIN")
                        // Solo admin: gestión del catálogo (CU-25 a CU-30) y subida de fotos
                        .requestMatchers("/categoria/**", "/producto/**", "/imagen").hasRole("ADMIN")
                        // Solo admin: gestión de usuarios (CU-39) y de pedidos
                        .requestMatchers(HttpMethod.GET, "/usuario", "/pedido").hasRole("ADMIN")
                        .requestMatchers("/usuario/*/acceso", "/pedido/*/estado").hasRole("ADMIN")
                        // Todo lo demás (comprar, mis pedidos, mi perfil): basta con iniciar sesión
                        .anyRequest().authenticated())
                // Respuestas con el mismo formato de RespuestaDTO
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> responder(res, 401, "Debe iniciar sesión (token ausente, inválido o expirado)"))
                        .accessDeniedHandler((req, res, ex) -> responder(res, 403, "Solo la administradora puede hacer esto")))
                // Nuestro filtro JWT va antes del filtro de usuario y contraseña de Spring Security
                .addFilterBefore(new FiltroJwt(jwtUtil, usuarioRepository), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    // BCrypt guarda un hash con sal y no se puede descifrar.
    // En el login se compara con passwordEncoder.matches
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void responder(HttpServletResponse response, int codigo, String mensaje) throws IOException {
        response.setStatus(codigo);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"estado\":\"error\",\"mensaje\":\"" + mensaje + "\",\"datos\":null}");
    }
}
