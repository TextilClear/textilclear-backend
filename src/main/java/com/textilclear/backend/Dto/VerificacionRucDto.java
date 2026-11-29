package com.textilclear.backend.Dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VerificacionRucDto {
    @NotBlank(message = "El enlace del documento o ficha RUC es obligatorio")
    private String documentoUrl;
}
