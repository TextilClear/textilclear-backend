package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.CustodiaResponseDto;

import java.util.List;

public interface CustodiaService {
    CustodiaResponseDto obtenerPorPedido(String idPedido);
    List<CustodiaResponseDto> listarTodas();
}
