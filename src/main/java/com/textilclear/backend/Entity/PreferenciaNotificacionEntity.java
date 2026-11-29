package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tm_preferencias_notificacion", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreferenciaNotificacionEntity {

    @Id
    @Column(name = "id_usuario", length = 36, nullable = false)
    private String idUsuario;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_pref_notificacion_usuario"))
    @JsonIgnore
    private UsuarioEntity usuario;

    @Column(name = "ofertas_relampago_activas", nullable = false)
    @Builder.Default
    private Boolean ofertasRelampagoActivas = true;

    @Column(name = "alertas_envio_activas", nullable = false)
    @Builder.Default
    private Boolean alertasEnvioActivas = true;

    @Column(name = "alertas_custodia_activas", nullable = false)
    @Builder.Default
    private Boolean alertasCustodiaActivas = true;

    @Column(name = "materiales_interes", length = 255, nullable = false)
    @Builder.Default
    private String materialesInteres = "Algodon Pima,Denim,Drill";

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @PrePersist
    @PreUpdate
    public void preSave() {
        this.fechaActualizacion = LocalDateTime.now();
        if (this.materialesInteres == null) {
            this.materialesInteres = "Algodon Pima,Denim,Drill";
        }
    }
}
