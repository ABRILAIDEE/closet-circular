package mx.utez.closet.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prenda_id")
    private Prenda prenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Usuario cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "punto_id")
    private PuntoEntrega punto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoPedido estado = EstadoPedido.APARTADO;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Pedido() {
    }

    public Pedido(Prenda prenda, Usuario cliente, PuntoEntrega punto) {
        this.prenda = prenda;
        this.cliente = cliente;
        this.punto = punto;
    }

    public Long getId() { return id; }
    public Prenda getPrenda() { return prenda; }
    public Usuario getCliente() { return cliente; }
    public PuntoEntrega getPunto() { return punto; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
