package cl.aleyleo.backend.dto;

// cambiar rol o estado de un usuario; los dos son opcionales
public class AccesoDTO {

    private String rol;
    private String estado;

    public AccesoDTO() {
    }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
