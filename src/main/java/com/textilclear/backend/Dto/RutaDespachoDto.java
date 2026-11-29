package com.textilclear.backend.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RutaDespachoDto {
    private Long id;

    @NotBlank(message = "El ID del conductor es obligatorio")
    private String idConductor;

    private String correoConductor;
    private LocalDate fechaAsignada;
    private String estado;
    private List<ParadaEntregaDto> paradas;
}
