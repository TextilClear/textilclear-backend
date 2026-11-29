package com.textilclear.backend.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompradorDto {
    private String idUsuario;

    @NotBlank(message = "El nombre completo es obligatorio")
    private String nombreCompleto;

    @NotBlank(message = "El DNI o RUC es obligatorio")
    private String dniORuc;

    @NotBlank(message = "La direccion de entrega es obligatoria")
    private String direccionEntrega;

    private String estado;
}
