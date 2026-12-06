package cl.aleyleo.backend.dto;

// todos los campos son opcionales: se cambia solo lo que venga
// si viene algo de la dirección, región, comuna, calle y número son obligatorios
public class PerfilDTO {

    private String correo;
    private String nombres;
    private String apellido;
    private String telefono;
    private String region;
    private String comuna;
    private String calle;
    private String numero;
    private String depto;

    public PerfilDTO() {
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getComuna() { return comuna; }
    public void setComuna(String comuna) { this.comuna = comuna; }

    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getDepto() { return depto; }
    public void setDepto(String depto) { this.depto = depto; }
}
