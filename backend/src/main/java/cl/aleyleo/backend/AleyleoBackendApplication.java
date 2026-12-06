package cl.aleyleo.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// sin el exclude Spring Security crea un usuario con clave al azar; el login ya es propio (JWT)
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class AleyleoBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(AleyleoBackendApplication.class, args);
	}

}
