package cl.aleyleo.backend.dto;

// respuesta del login: el token y quién entró
public class SesionDTO {

    private String token;
    private Long usuarioId;
    private String correo;
    private String rol;

    public SesionDTO(String token, Long usuarioId, String correo, String rol) {
        this.token = token;
        this.usuarioId = usuarioId;
        this.correo = correo;
        this.rol = rol;
    }

    public String getToken() { return token; }
    public Long getUsuarioId() { return usuarioId; }
    public String getCorreo() { return correo; }
    public String getRol() { return rol; }
}
