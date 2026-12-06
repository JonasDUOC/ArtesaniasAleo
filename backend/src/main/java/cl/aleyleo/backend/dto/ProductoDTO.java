package cl.aleyleo.backend.dto;

import java.util.ArrayList;
import java.util.List;

// para crear o editar un producto: la categoría llega como id y las imágenes como lista de URLs
// (las que devuelve POST /imagen)
public class ProductoDTO {

    private Long categoriaId;
    private String titulo;
    private String descripcion;
    private Integer precio;
    private Integer stock;
    private String estado;
    private List<String> imagenes = new ArrayList<>();

    public ProductoDTO() {
    }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getPrecio() { return precio; }
    public void setPrecio(Integer precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public List<String> getImagenes() { return imagenes; }
    public void setImagenes(List<String> imagenes) { this.imagenes = imagenes; }
}
