package cl.aleyleo.backend.dto;

// datos del login, como el LoginDTO de los videos
public class LoginDTO {

    private String correo;
    private String contrasena;

    public LoginDTO() {
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
