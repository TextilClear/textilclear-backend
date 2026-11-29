package com.textilclear.backend.Dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenReputacionDto {
    private String idFabricante;
    private String razonSocial;
    private String distrito;
    private String estadoVerificacion;
    private Double promedioCalificacion;
    private Long totalResenas;
    private Long cincoEstrellas;
    private Long cuatroEstrellas;
    private Long tresEstrellas;
    private Long dosEstrellas;
    private Long unaEstrella;
}
