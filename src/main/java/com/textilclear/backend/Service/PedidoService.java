package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.PedidoRequestDto;
import com.textilclear.backend.Dto.PedidoResponseDto;

import java.util.List;

public interface PedidoService {
    PedidoResponseDto crearPedido(PedidoRequestDto dto);
    List<PedidoResponseDto> listarPedidos();
    List<PedidoResponseDto> listarPorComprador(String idComprador);
    List<PedidoResponseDto> listarPorFabricante(String idFabricante);
    com.textilclear.backend.Dto.PageResponseDto<PedidoResponseDto> listarPaginado(String idComprador, String idFabricante, int page, int size);
    PedidoResponseDto obtenerPorId(String id);
    PedidoResponseDto confirmarEntrega(String idPedido);
    PedidoResponseDto cancelarPedido(String idPedido);
    PedidoResponseDto abrirDisputa(String idPedido, String motivo);
    PedidoResponseDto resolverDisputa(String idPedido, String resolucion);
}
