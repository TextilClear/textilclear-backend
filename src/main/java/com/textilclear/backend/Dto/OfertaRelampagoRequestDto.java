package com.textilclear.backend.Dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfertaRelampagoRequestDto {

    @NotBlank(message = "El ID del lote es obligatorio")
    private String idLote;

    @NotNull(message = "El porcentaje de descuento es obligatorio")
    @DecimalMin(value = "1.00", message = "El descuento minimo es 1%")
    @DecimalMax(value = "90.00", message = "El descuento maximo es 90%")
    private BigDecimal porcentajeDescuento;

    @NotNull(message = "La duracion en horas es obligatoria")
    @Min(value = 1, message = "La duracion minima es 1 hora")
    private Integer horasDuracion; // Maximo 72h segun US08
}
