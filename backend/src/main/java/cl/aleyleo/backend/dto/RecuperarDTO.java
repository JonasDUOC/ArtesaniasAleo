package cl.aleyleo.backend.dto;

// correo, código de verificación y contraseña nueva
public class RecuperarDTO {

    private String correo;
    private String codigo;
    private String contrasena;

    public RecuperarDTO() {
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
