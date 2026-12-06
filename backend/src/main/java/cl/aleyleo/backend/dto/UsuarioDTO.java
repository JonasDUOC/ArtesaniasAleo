package cl.aleyleo.backend.dto;

import cl.aleyleo.backend.model.Direccion;
import cl.aleyleo.backend.model.PerfilUsuario;
import cl.aleyleo.backend.model.Usuario;

import java.util.List;

// junta Usuario, perfil y direcciones. Se usa en vez de la entidad para no exponer la contraseña ni caer en el bucle
public class UsuarioDTO {

    private Long id;
    private String correo;
    private String rol;
    private String estado;
    private String rut;
    private String nombres;
    private String apellido;
    private String telefono;
    private List<Direccion> direcciones;

    public UsuarioDTO() {
    }

    public UsuarioDTO(Usuario usuario, PerfilUsuario perfil, List<Direccion> direcciones) {
        this.id = usuario.getId();
        this.correo = usuario.getCorreo();
        this.rol = usuario.getRol();
        this.estado = usuario.getEstado();
        if (perfil != null) { // la administradora no tiene perfil
            this.rut = perfil.getRut();
            this.nombres = perfil.getNombres();
            this.apellido = perfil.getApellido();
            this.telefono = perfil.getTelefono();
        }
        this.direcciones = direcciones;
    }

    public Long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
    public String getEstado() { return estado; }
    public String getRut() { return rut; }
    public String getNombres() { return nombres; }
    public String getApellido() { return apellido; }
    public String getTelefono() { return telefono; }
    public List<Direccion> getDirecciones() { return direcciones; }
}
