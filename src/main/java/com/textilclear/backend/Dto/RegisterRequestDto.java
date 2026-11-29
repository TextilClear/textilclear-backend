package com.textilclear.backend.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequestDto {

    @NotBlank(message = "El correo electronico es obligatorio")
    @Email(message = "El formato de correo es invalido")
    @io.swagger.v3.oas.annotations.media.Schema(example = "nuevo.usuario@empresa.pe", description = "Correo institucional o personal")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @io.swagger.v3.oas.annotations.media.Schema(example = "ClaveSegura123!", description = "Contraseña de acceso")
    private String contrasena;

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(regexp = "^[0-9]{9}$", message = "El telefono debe contener exactamente 9 digitos numericos")
    @io.swagger.v3.oas.annotations.media.Schema(example = "987654321", description = "Telefono de 9 digitos")
    private String telefono;

    @NotBlank(message = "El rol es obligatorio (FABRICANTE, COMPRADOR, CONDUCTOR, ADMIN)")
    @io.swagger.v3.oas.annotations.media.Schema(example = "FABRICANTE", allowableValues = {"FABRICANTE", "COMPRADOR", "CONDUCTOR", "ADMIN"})
    private String rol;

    // Campos especificos para FABRICANTE
    @io.swagger.v3.oas.annotations.media.Schema(example = "20601234567", description = "RUC de 11 digitos")
    private String ruc;

    @io.swagger.v3.oas.annotations.media.Schema(example = "Textiles Gamarra S.A.C.", description = "Razon social del taller")
    private String razonSocial;

    @io.swagger.v3.oas.annotations.media.Schema(example = "Jr. Gamarra 1234, Galeria Guizado", description = "Direccion del taller")
    private String direccionTaller;

    @io.swagger.v3.oas.annotations.media.Schema(example = "La Victoria", description = "Distrito del taller")
    private String distrito;

    @io.swagger.v3.oas.annotations.media.Schema(example = "https://textilclear.pe/docs/ficha_ruc.pdf", description = "Ficha RUC")
    private String documentoUrl;

    // Campos especificos para COMPRADOR
    @io.swagger.v3.oas.annotations.media.Schema(example = "Juan Perez Confecciones", description = "Nombre o razon comercial")
    private String nombreCompleto;

    @io.swagger.v3.oas.annotations.media.Schema(example = "10456789123", description = "DNI (8 digitos) o RUC (11 digitos)")
    private String dniORuc;

    @io.swagger.v3.oas.annotations.media.Schema(example = "Av. Larco 456, Miraflores", description = "Direccion de destino de compras")
    private String direccionEntrega;
}
