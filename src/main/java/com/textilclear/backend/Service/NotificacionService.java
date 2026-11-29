package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.NotificacionDto;
import com.textilclear.backend.Dto.PreferenciaNotificacionDto;

import java.util.List;

public interface NotificacionService {
    List<NotificacionDto> listarPorUsuario(String idUsuario);
    com.textilclear.backend.Dto.PageResponseDto<NotificacionDto> listarPorUsuarioPaginado(String idUsuario, int page, int size);
    long contarNoLeidas(String idUsuario);
    NotificacionDto marcarLeida(Long idNotificacion);
    void marcarTodasLeidas(String idUsuario);
    PreferenciaNotificacionDto obtenerPreferencias(String idUsuario);
    PreferenciaNotificacionDto actualizarPreferencias(String idUsuario, PreferenciaNotificacionDto dto);
    void crearNotificacion(String idUsuario, String titulo, String mensaje, String tipo, String idReferencia);
    void notificarOfertaRelampago(String material, String tituloLote, String razonSocial, String descuento, String idLote);
}
