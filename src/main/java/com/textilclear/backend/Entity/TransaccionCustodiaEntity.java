package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tm_transacciones_custodia", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransaccionCustodiaEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_pedido", nullable = false)
    @JsonIgnoreProperties({"transaccionCustodia"})
    private PedidoEntity pedido;

    @Column(name = "monto_retenido", precision = 10, scale = 2, nullable = false)
    private BigDecimal montoRetenido;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // 'RETENIDO', 'LIBERADO', 'REEMBOLSADO'

    @Column(name = "referencia_pasarela", length = 100, nullable = false)
    private String referenciaPasarela;

    @Column(name = "fecha_liberacion")
    private LocalDateTime fechaLiberacion;

    @PrePersist
    public void prePersist() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "RETENIDO";
        }
        if (this.referenciaPasarela == null || this.referenciaPasarela.isBlank()) {
            this.referenciaPasarela = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
}
