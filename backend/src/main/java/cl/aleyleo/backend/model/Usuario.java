package cl.aleyleo.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// datos de acceso. Los personales están en PerfilUsuario, como Usuario y Persona en los videos
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String correo;

    // se guarda el hash BCrypt; @JsonIgnore para que no salga en el JSON
    @JsonIgnore
    @Column(nullable = false, length = 100)
    private String contrasena;

    // "cliente" o "admin"
    @Column(nullable = false, length = 10)
    private String rol;

    // "activo" o "bloqueado": un bloqueado no puede iniciar sesión
    @Column(nullable = false, length = 10)
    private String estado;

    @Column(nullable = false)
    private LocalDateTime fechaRegistro;

    // lado inverso del 1 a 1 (mappedBy)
    @JsonIgnore
    @OneToOne(mappedBy = "usuario")
    private PerfilUsuario perfil;

    public Usuario() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public PerfilUsuario getPerfil() { return perfil; }
    public void setPerfil(PerfilUsuario perfil) { this.perfil = perfil; }
}
