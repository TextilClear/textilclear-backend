package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tm_compradores", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompradorEntity {

    @Id
    @Column(name = "id_usuario", length = 36, nullable = false)
    private String idUsuario;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_comprador_usuario"))
    @JsonIgnore
    private UsuarioEntity usuario;

    @Column(name = "nombre_completo", length = 120, nullable = false)
    private String nombreCompleto;

    @Column(name = "dni_o_ruc", length = 11, nullable = false)
    private String dniORuc;

    @Column(name = "direccion_entrega", length = 200, nullable = false)
    private String direccionEntrega;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado; // 'ACTIVO', 'BLOQUEADO'

    @PrePersist
    public void prePersist() {
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVO";
        }
    }
}
