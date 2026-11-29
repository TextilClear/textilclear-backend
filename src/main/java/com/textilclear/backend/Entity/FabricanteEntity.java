package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tm_fabricantes", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FabricanteEntity {

    @Id
    @Column(name = "id_usuario", length = 36, nullable = false)
    private String idUsuario;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_fabricante_usuario"))
    @JsonIgnore
    private UsuarioEntity usuario;

    @Column(name = "ruc", length = 11, nullable = false, unique = true)
    private String ruc;

    @Column(name = "razon_social", length = 150, nullable = false)
    private String razonSocial;

    @Column(name = "direccion_taller", length = 200, nullable = false)
    private String direccionTaller;

    @Column(name = "distrito", length = 50, nullable = false)
    private String distrito;

    @Column(name = "estado_verificacion", length = 20, nullable = false)
    private String estadoVerificacion; // 'PENDIENTE', 'VERIFICADO', 'RECHAZADO'

    @Column(name = "documento_url", length = 255)
    private String documentoUrl;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado; // 'ACTIVO', 'INACTIVO'

    @PrePersist
    public void prePersist() {
        if (this.estadoVerificacion == null || this.estadoVerificacion.isBlank()) {
            this.estadoVerificacion = "PENDIENTE";
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVO";
        }
    }
}
