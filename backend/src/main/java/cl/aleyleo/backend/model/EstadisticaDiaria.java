package cl.aleyleo.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

// una fila por día con ventas y visitas
@Entity
@Table(name = "estadistica_diaria")
public class EstadisticaDiaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate fecha;

    @Column(nullable = false)
    private Integer ventas = 0;

    @Column(nullable = false)
    private Integer visitas = 0;

    public EstadisticaDiaria() {
    }

    public EstadisticaDiaria(LocalDate fecha, int ventas, int visitas) {
        this.fecha = fecha;
        this.ventas = ventas;
        this.visitas = visitas;
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public Integer getVentas() { return ventas; }
    public void setVentas(Integer ventas) { this.ventas = ventas; }
    public Integer getVisitas() { return visitas; }
    public void setVisitas(Integer visitas) { this.visitas = visitas; }
}
