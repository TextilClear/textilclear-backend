package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tm_ofertas_relampago", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfertaRelampagoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_lote", nullable = false,
            foreignKey = @ForeignKey(name = "fk_oferta_lote"))
    @JsonIgnoreProperties({"ofertasRelampago", "imagenes"})
    private LoteEntity lote;

    @Column(name = "porcentaje_descuento", precision = 5, scale = 2, nullable = false)
    private BigDecimal porcentajeDescuento;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado; // 'ACTIVA', 'FINALIZADA', 'CANCELADA'

    @PrePersist
    public void prePersist() {
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVA";
        }
    }
}
