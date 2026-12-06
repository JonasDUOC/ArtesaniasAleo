package cl.aleyleo.backend.dto;

// Un producto del carro y cuántas unidades se compran
public class ItemPedidoDTO {

    private Long productoId;
    private Integer cantidad;

    public ItemPedidoDTO() {
    }

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
