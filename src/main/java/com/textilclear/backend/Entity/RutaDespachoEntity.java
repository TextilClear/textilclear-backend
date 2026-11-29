package com.textilclear.backend.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tm_rutas_despacho", schema = "tx")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutaDespachoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_conductor", nullable = false)
    @JsonIgnoreProperties({"contrasenaHash"})
    private UsuarioEntity conductor;

    @Column(name = "fecha_asignada", nullable = false)
    private LocalDate fechaAsignada;

    @Column(name = "estado", length = 20, nullable = false)
    private String estado; // 'PLANIFICADA', 'EN_PROCESO', 'COMPLETADA', 'CANCELADA'

    @OneToMany(mappedBy = "ruta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties({"ruta"})
    @Builder.Default
    private List<ParadaEntregaEntity> paradas = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.fechaAsignada == null) {
            this.fechaAsignada = LocalDate.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "PLANIFICADA";
        }
    }
}
