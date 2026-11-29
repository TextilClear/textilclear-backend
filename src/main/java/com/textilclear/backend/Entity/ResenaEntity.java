package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tm_resenas", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResenaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido", nullable = false)
    private PedidoEntity pedido;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_fabricante", nullable = false)
    private FabricanteEntity fabricante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_comprador", nullable = false)
    private CompradorEntity comprador;

    @Column(name = "calificacion", nullable = false)
    private Integer calificacion; // 1 a 5 estrellas

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado; // 'PUBLICADA', 'MODERADA', 'OCULTA'

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "PUBLICADA";
        }
    }
}
