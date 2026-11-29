package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.ParadaEntregaDto;
import com.textilclear.backend.Dto.RutaDespachoDto;
import com.textilclear.backend.Dto.RutaOptimizadaDto;
import com.textilclear.backend.Dto.SeguimientoEnvioDto;

import java.util.List;

public interface LogisticaService {
    RutaDespachoDto crearRuta(RutaDespachoDto dto);
    ParadaEntregaDto agregarParada(Long idRuta, ParadaEntregaDto dto);
    List<RutaDespachoDto> listarRutas();
    RutaDespachoDto obtenerRuta(Long id);
    ParadaEntregaDto actualizarEstadoParada(Long idParada, String nuevoEstado);
    RutaOptimizadaDto optimizarRuta(Long idRuta);
    RutaOptimizadaDto recalcularRutaOmitiendoParada(Long idRuta, Long idParadaOmitida);
    SeguimientoEnvioDto obtenerSeguimientoPorPedido(String idPedido);
}
