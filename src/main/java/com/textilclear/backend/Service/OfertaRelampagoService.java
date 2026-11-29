package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.OfertaRelampagoRequestDto;
import com.textilclear.backend.Dto.OfertaRelampagoResponseDto;

import java.util.List;

public interface OfertaRelampagoService {
    OfertaRelampagoResponseDto activarOferta(OfertaRelampagoRequestDto dto);
    List<OfertaRelampagoResponseDto> listarOfertasActivas();
    com.textilclear.backend.Dto.PageResponseDto<OfertaRelampagoResponseDto> listarOfertasActivasPaginado(int page, int size);
    OfertaRelampagoResponseDto cancelarOferta(Long id);
}
