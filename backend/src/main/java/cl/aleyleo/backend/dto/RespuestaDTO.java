package cl.aleyleo.backend.dto;

// respuesta común de la API: la app mira "estado" y muestra "mensaje". T es el tipo del dato
public class RespuestaDTO<T> {

    private String estado;   // "ok" o "error"
    private String mensaje;
    private T datos;

    public RespuestaDTO() {
    }

    public RespuestaDTO(String estado, String mensaje, T datos) {
        this.estado = estado;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public static <T> RespuestaDTO<T> ok(String mensaje, T datos) {
        return new RespuestaDTO<>("ok", mensaje, datos);
    }

    public static <T> RespuestaDTO<T> error(String mensaje) {
        return new RespuestaDTO<>("error", mensaje, null);
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public T getDatos() { return datos; }
    public void setDatos(T datos) { this.datos = datos; }
}
