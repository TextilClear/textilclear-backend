package com.textilclear.backend.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParadaEntregaDto {
    private Long id;
    private Long idRuta;

    @NotBlank(message = "El ID del pedido es obligatorio")
    private String idPedido;

    private Integer secuenciaParada;
    private String estado;
    private String direccionEnvio;
    private String nombreComprador;
}
