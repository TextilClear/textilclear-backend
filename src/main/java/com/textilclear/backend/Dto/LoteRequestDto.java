package com.textilclear.backend.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoteRequestDto {

    @NotBlank(message = "El ID del fabricante es obligatorio")
    private String idFabricante;

    @NotBlank(message = "El titulo del lote es obligatorio")
    private String titulo;

    @NotBlank(message = "El tipo de producto es obligatorio (PRENDA_CONFECCIONADA, ROLLO_DE_TELA)")
    private String tipoProducto;

    @NotBlank(message = "El material predominante es obligatorio")
    private String material;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;

    @NotNull(message = "El precio unitario es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio unitario debe ser mayor a 0")
    private BigDecimal precioUnitario;

    private BigDecimal precioSugeridoIa;

    private List<String> imagenesUrls;
}
