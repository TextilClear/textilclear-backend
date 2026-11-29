package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.FabricanteDto;
import com.textilclear.backend.Dto.VerificacionRucDto;

import java.util.List;

public interface FabricanteService {
    List<FabricanteDto> listar();
    com.textilclear.backend.Dto.PageResponseDto<FabricanteDto> listarPaginado(int page, int size);
    FabricanteDto obtenerPorId(String idUsuario);
    FabricanteDto actualizar(String idUsuario, FabricanteDto dto);
    FabricanteDto solicitarVerificacion(String idUsuario, VerificacionRucDto dto);
    FabricanteDto cambiarEstadoVerificacion(String idUsuario, String nuevoEstado);
}
