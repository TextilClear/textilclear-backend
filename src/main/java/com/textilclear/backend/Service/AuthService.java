package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.AuthResponseDto;
import com.textilclear.backend.Dto.LoginRequestDto;
import com.textilclear.backend.Dto.RegisterRequestDto;
import com.textilclear.backend.Entity.UsuarioEntity;

public interface AuthService {
    AuthResponseDto registrar(RegisterRequestDto request);
    AuthResponseDto login(LoginRequestDto request);
    AuthResponseDto obtenerPerfilActual(String correo);
    UsuarioEntity obtenerUsuarioPorCorreo(String correo);
}
