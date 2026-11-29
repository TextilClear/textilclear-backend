package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "tm_auditoria", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_usuario")
    @JsonIgnoreProperties({"contrasenaHash"})
    private UsuarioEntity usuario;

    @Column(name = "nombre_tabla", length = 40, nullable = false)
    private String nombreTabla;

    @Column(name = "id_registro_afectado", length = 36, nullable = false)
    private String idRegistroAfectado;

    @Column(name = "tipo_operacion", length = 10, nullable = false)
    private String tipoOperacion; // 'INSERT', 'UPDATE', 'DELETE'

    @Column(name = "datos_anteriores", columnDefinition = "TEXT")
    private String datosAnteriores;

    @Column(name = "datos_nuevos", columnDefinition = "TEXT")
    private String datosNuevos;

    @Column(name = "direccion_ip", length = 45, nullable = false)
    private String direccionIp;

    @Column(name = "estado", length = 15, nullable = false)
    private String estado;

    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora;

    @PrePersist
    public void prePersist() {
        if (this.fechaHora == null) {
            this.fechaHora = LocalDateTime.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "SUCCESS";
        }
        if (this.direccionIp == null || this.direccionIp.isBlank()) {
            this.direccionIp = "127.0.0.1";
        }
    }
}
