package mx.utez.closet.model;

import jakarta.persistence.*;

/** Lugar publico donde se ven el vendedor y el cliente. */
@Entity
@Table(name = "punto_entrega")
public class PuntoEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    @Column(nullable = false, length = 160)
    private String direccion;

    public PuntoEntrega() {
    }

    public PuntoEntrega(String nombre, String direccion) {
        this.nombre = nombre;
        this.direccion = direccion;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
