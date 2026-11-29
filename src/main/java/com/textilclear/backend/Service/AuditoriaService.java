package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.AuditoriaDto;
import com.textilclear.backend.Dto.PageResponseDto;
import com.textilclear.backend.Entity.AuditoriaEntity;

import java.util.List;

public interface AuditoriaService {
    AuditoriaEntity registrar(String idUsuario, String tabla, String idRegistro, String tipoOperacion,
                              String datosAnteriores, String datosNuevos, String ip);
    AuditoriaEntity registrarEvento(String idUsuario, String tabla, String idRegistro, String tipoOperacion,
                                    String datosAnteriores, String datosNuevos);
    List<AuditoriaDto> listarPorTabla(String tabla);
    List<AuditoriaDto> listarPorRegistro(String tabla, String idRegistro);
    List<AuditoriaDto> listarPorUsuario(String idUsuario);
    List<AuditoriaDto> listarPorOperacion(String tipoOperacion);
    List<AuditoriaDto> listarTodos();
    PageResponseDto<AuditoriaDto> listarPaginado(String tabla, String tipoOperacion, int page, int size);
}
