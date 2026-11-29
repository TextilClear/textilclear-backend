package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.MensajeContactoDto;

import java.util.List;

public interface ContactoService {
    MensajeContactoDto registrarMensaje(MensajeContactoDto dto);
    List<MensajeContactoDto> listarMensajes();
    MensajeContactoDto marcarAtendido(Long id);
}
