package cl.aleyleo.backend.dto;

// nuevo estado de un pedido (lo manda la admin)
public class EstadoDTO {

    private String estado;

    public EstadoDTO() {
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
