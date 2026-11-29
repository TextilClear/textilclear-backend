package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.CompradorDto;

import java.util.List;

public interface CompradorService {
    List<CompradorDto> listar();
    CompradorDto obtenerPorId(String idUsuario);
    CompradorDto actualizar(String idUsuario, CompradorDto dto);
}
