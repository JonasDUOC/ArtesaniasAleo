package cl.aleyleo.backend.dto;

import java.util.ArrayList;
import java.util.List;

// lo que manda la app al comprar. Sin precios ni usuario: el precio sale de la BD y el usuario del token
public class PedidoDTO {

    private List<ItemPedidoDTO> items = new ArrayList<>();

    public PedidoDTO() {
    }

    public List<ItemPedidoDTO> getItems() { return items; }
    public void setItems(List<ItemPedidoDTO> items) { this.items = items; }
}
