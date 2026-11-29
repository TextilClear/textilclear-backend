package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tm_lotes", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_fabricante", nullable = false,
            foreignKey = @ForeignKey(name = "fk_lote_fabricante"))
    private FabricanteEntity fabricante;

    @Column(name = "titulo", length = 120, nullable = false)
    private String titulo;

    @Column(name = "tipo_producto", length = 30, nullable = false)
    private String tipoProducto; // 'PRENDA_CONFECCIONADA', 'ROLLO_DE_TELA', 'INSUMO_TEXTIL'

    @Column(name = "material", length = 50, nullable = false)
    private String material;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", precision = 10, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @Column(name = "precio_total", precision = 10, scale = 2, nullable = false)
    private BigDecimal precioTotal;

    @Column(name = "precio_sugerido_ia", precision = 10, scale = 2)
    private BigDecimal precioSugeridoIa;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // 'DISPONIBLE', 'RESERVADO', 'VENDIDO', 'PAUSADO'

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"lote"})
    @Builder.Default
    private List<ImagenLoteEntity> imagenes = new ArrayList<>();

    @OneToMany(mappedBy = "lote", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"lote"})
    @Builder.Default
    private List<OfertaRelampagoEntity> ofertasRelampago = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "DISPONIBLE";
        }
        if (this.precioTotal == null && this.precioUnitario != null && this.cantidad != null) {
            this.precioTotal = this.precioUnitario.multiply(BigDecimal.valueOf(this.cantidad));
        }
    }
}
