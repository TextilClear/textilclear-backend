package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.OfertaRelampagoRequestDto;
import com.textilclear.backend.Dto.OfertaRelampagoResponseDto;
import com.textilclear.backend.Entity.LoteEntity;
import com.textilclear.backend.Entity.OfertaRelampagoEntity;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.LoteRepository;
import com.textilclear.backend.Repository.OfertaRelampagoRepository;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.NotificacionService;
import com.textilclear.backend.Service.OfertaRelampagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfertaRelampagoServiceImpl implements OfertaRelampagoService {

    private final OfertaRelampagoRepository ofertaRepository;
    private final LoteRepository loteRepository;
    private final AuditoriaService auditoriaService;
    private final NotificacionService notificacionService;

    @Override
    @Transactional
    public OfertaRelampagoResponseDto activarOferta(OfertaRelampagoRequestDto dto) {
        LoteEntity lote = loteRepository.findById(dto.getIdLote())
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con ID: " + dto.getIdLote()));

        if (!"DISPONIBLE".equalsIgnoreCase(lote.getEstado())) {
            throw new BadRequestException("Solo se puede activar oferta relampago en lotes DISPONIBLES");
        }

        if (dto.getHorasDuracion() > 72) {
            throw new BadRequestException("La duracion maxima de una oferta relampago es de 72 horas");
        }

        List<OfertaRelampagoEntity> activasPrevias = ofertaRepository.findByLote_IdAndEstado(dto.getIdLote(), "ACTIVA");
        for (OfertaRelampagoEntity previa : activasPrevias) {
            previa.setEstado("FINALIZADA");
            ofertaRepository.save(previa);
        }
        ofertaRepository.flush();

        LocalDateTime expiracion = LocalDateTime.now().plusHours(dto.getHorasDuracion());

        OfertaRelampagoEntity oferta = OfertaRelampagoEntity.builder()
                .lote(lote)
                .porcentajeDescuento(dto.getPorcentajeDescuento())
                .fechaExpiracion(expiracion)
                .estado("ACTIVA")
                .build();

        OfertaRelampagoEntity guardada = ofertaRepository.save(oferta);

        auditoriaService.registrarEvento(
                lote.getFabricante().getIdUsuario(),
                "tm_ofertas_relampago",
                String.valueOf(guardada.getId()),
                "INSERT",
                null,
                "Activacion de oferta relampago: " + dto.getPorcentajeDescuento() + "% por " + dto.getHorasDuracion() + "h en lote " + lote.getTitulo()
        );

        // US08: Notificar automaticamente a compradores suscritos a este material
        notificacionService.notificarOfertaRelampago(
                lote.getMaterial(),
                lote.getTitulo(),
                lote.getFabricante().getRazonSocial(),
                dto.getPorcentajeDescuento().stripTrailingZeros().toPlainString(),
                lote.getId()
        );

        return convertirADto(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfertaRelampagoResponseDto> listarOfertasActivas() {
        return ofertaRepository.findByEstadoAndFechaExpiracionAfterOrderByFechaExpiracionAsc("ACTIVA", LocalDateTime.now())
                .stream()
                .filter(o -> "DISPONIBLE".equalsIgnoreCase(o.getLote().getEstado()))
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<OfertaRelampagoResponseDto> listarOfertasActivasPaginado(int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));
        return com.textilclear.backend.Dto.PageResponseDto.from(
                ofertaRepository.findByEstadoAndFechaExpiracionAfterAndLote_EstadoOrderByFechaExpiracionAsc(
                        "ACTIVA", LocalDateTime.now(), "DISPONIBLE", pageable),
                this::convertirADto);
    }

    @Override
    @Transactional
    public OfertaRelampagoResponseDto cancelarOferta(Long id) {
        OfertaRelampagoEntity oferta = ofertaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Oferta relampago no encontrada con ID: " + id));

        String estadoAnterior = oferta.getEstado();
        oferta.setEstado("CANCELADA");
        OfertaRelampagoEntity guardada = ofertaRepository.save(oferta);

        auditoriaService.registrarEvento(
                oferta.getLote().getFabricante().getIdUsuario(),
                "tm_ofertas_relampago",
                String.valueOf(id),
                "UPDATE",
                "Estado: " + estadoAnterior,
                "Estado: CANCELADA"
        );

        return convertirADto(guardada);
    }

    private OfertaRelampagoResponseDto convertirADto(OfertaRelampagoEntity entity) {
        BigDecimal precioOriginal = entity.getLote().getPrecioUnitario();
        BigDecimal factor = BigDecimal.ONE.subtract(entity.getPorcentajeDescuento().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        BigDecimal conDescuento = precioOriginal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        boolean expirada = entity.getFechaExpiracion().isBefore(LocalDateTime.now());

        return OfertaRelampagoResponseDto.builder()
                .id(entity.getId())
                .idLote(entity.getLote().getId())
                .tituloLote(entity.getLote().getTitulo())
                .precioOriginal(precioOriginal)
                .porcentajeDescuento(entity.getPorcentajeDescuento())
                .precioConDescuento(conDescuento)
                .fechaExpiracion(entity.getFechaExpiracion())
                .estado(entity.getEstado())
                .estaExpirada(expirada)
                .build();
    }
}
