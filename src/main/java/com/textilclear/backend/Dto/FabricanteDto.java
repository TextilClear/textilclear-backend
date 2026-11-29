package com.textilclear.backend.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FabricanteDto {
    private String idUsuario;

    @NotBlank(message = "El RUC es obligatorio")
    @Pattern(regexp = "^[0-9]{11}$", message = "El RUC debe tener 11 digitos")
    private String ruc;

    @NotBlank(message = "La razon social es obligatoria")
    private String razonSocial;

    @NotBlank(message = "La direccion del taller es obligatoria")
    private String direccionTaller;

    @NotBlank(message = "El distrito es obligatorio")
    private String distrito;

    private String estadoVerificacion;
    private String documentoUrl;
    private String estado;
}
