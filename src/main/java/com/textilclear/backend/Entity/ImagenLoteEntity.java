package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tm_imagenes_lote", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImagenLoteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lote", nullable = false)
    @JsonIgnoreProperties({"imagenes", "ofertaRelampago", "fabricante"})
    private LoteEntity lote;

    @Column(name = "url_imagen", length = 255, nullable = false)
    private String urlImagen;

    @Column(name = "orden")
    private Integer orden;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado; // 'ACTIVO', 'ELIMINADO'

    @PrePersist
    public void prePersist() {
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVO";
        }
    }
}
