package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tm_paradas_entrega", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParadaEntregaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ruta", nullable = false)
    @JsonIgnoreProperties({"paradas"})
    private RutaDespachoEntity ruta;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido", nullable = false)
    private PedidoEntity pedido;

    @Column(name = "secuencia_parada", nullable = false)
    private Integer secuenciaParada;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // 'PENDIENTE', 'ENTREGADO', 'REPROGRAMADO', 'FALLIDO'

    @PrePersist
    public void prePersist() {
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "PENDIENTE";
        }
        if (this.secuenciaParada == null) {
            this.secuenciaParada = 1;
        }
    }
}
