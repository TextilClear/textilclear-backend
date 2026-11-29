package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.LoteRequestDto;
import com.textilclear.backend.Dto.LoteResponseDto;
import com.textilclear.backend.Dto.PrecioIaRequestDto;
import com.textilclear.backend.Dto.PrecioIaResponseDto;

import java.math.BigDecimal;
import java.util.List;

public interface LoteService {
    LoteResponseDto publicarLote(LoteRequestDto dto);
    LoteResponseDto actualizarLote(String id, LoteRequestDto dto);
    List<LoteResponseDto> listarTodos();
    List<LoteResponseDto> listarDisponibles();
    List<LoteResponseDto> listarPorFabricante(String idFabricante);
    LoteResponseDto obtenerPorId(String id);
    List<LoteResponseDto> filtrarLotes(String search, String tipoProducto, String material, String distrito,
                                       Integer minCantidad, BigDecimal minPrecio, BigDecimal maxPrecio,
                                       String estado, Boolean soloOfertas);
    com.textilclear.backend.Dto.PageResponseDto<LoteResponseDto> filtrarLotesPaginado(
            String search, String tipoProducto, String material, String distrito,
            Integer minCantidad, BigDecimal minPrecio, BigDecimal maxPrecio,
            String estado, Boolean soloOfertas, int page, int size);
    PrecioIaResponseDto calcularPrecioSugeridoIa(PrecioIaRequestDto dto);
    LoteResponseDto cambiarEstado(String id, String nuevoEstado);
}
