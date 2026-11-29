package com.textilclear.backend.Dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoRequestDto {

    @NotBlank(message = "El ID del comprador es obligatorio")
    private String idComprador;

    @NotBlank(message = "El ID del lote es obligatorio")
    private String idLote;

    @NotBlank(message = "La direccion de envio es obligatoria")
    private String direccionEnvio;

    @DecimalMin(value = "0.00", message = "El costo de envio no puede ser negativo")
    private BigDecimal costoEnvio;
}
