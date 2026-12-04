package mx.utez.closet.model;

import jakarta.persistence.*;

/** La foto va en su propia tabla para no cargarla al listar el catalogo. */
@Entity
@Table(name = "foto")
public class Foto {

    @Id
    @Column(name = "prenda_id")
    private Long prendaId;

    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] datos;

    public Foto() {
    }

    public Foto(Long prendaId, byte[] datos) {
        this.prendaId = prendaId;
        this.datos = datos;
    }

    public byte[] getDatos() { return datos; }
}
