package com.textilclear.backend.Dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResenaDto {
    private Long id;

    @NotBlank(message = "El ID del pedido es obligatorio")
    private String idPedido;

    @NotBlank(message = "El ID del fabricante es obligatorio")
    private String idFabricante;

    @NotBlank(message = "El ID del comprador es obligatorio")
    private String idComprador;

    private String nombreComprador;
    private String razonSocialFabricante;

    @NotNull(message = "La calificacion es obligatoria")
    @Min(value = 1, message = "La calificacion minima es 1")
    @Max(value = 5, message = "La calificacion maxima es 5")
    private Integer calificacion;

    private String comentario;
    private String estado;
    private LocalDateTime fechaCreacion;
}
