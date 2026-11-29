package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.ResenaDto;
import com.textilclear.backend.Dto.ResumenReputacionDto;

import java.util.List;

public interface ResenaService {
    ResenaDto crearResena(ResenaDto dto);
    List<ResenaDto> listarPorFabricante(String idFabricante);
    ResumenReputacionDto obtenerResumenFabricante(String idFabricante);
    List<ResenaDto> listarTodas();
    com.textilclear.backend.Dto.PageResponseDto<ResenaDto> listarTodasPaginado(int page, int size);
}
