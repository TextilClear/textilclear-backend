package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.ResenaDto;
import com.textilclear.backend.Dto.ResumenReputacionDto;
import com.textilclear.backend.Entity.*;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.*;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.ResenaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResenaServiceImpl implements ResenaService {

    private final ResenaRepository resenaRepository;
    private final PedidoRepository pedidoRepository;
    private final FabricanteRepository fabricanteRepository;
    private final CompradorRepository compradorRepository;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional
    public ResenaDto crearResena(ResenaDto dto) {
        PedidoEntity pedido = pedidoRepository.findById(dto.getIdPedido())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + dto.getIdPedido()));

        // US09 Escenario 2: Solo puede calificar quien compro realmente ese pedido y ya lo recibio
        if (!pedido.getComprador().getIdUsuario().equals(dto.getIdComprador())) {
            throw new BadRequestException("Solo el comprador titular del pedido puede calificar al fabricante");
        }
        if (!"ENTREGADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("Solo puedes calificar una compra una vez confirmada la entrega (Estado actual: " + pedido.getEstado() + ")");
        }
        if (resenaRepository.existsByPedido_Id(dto.getIdPedido())) {
            throw new BadRequestException("Este pedido ya cuenta con una reseña registrada");
        }

        FabricanteEntity fabricante = fabricanteRepository.findById(pedido.getLote().getFabricante().getIdUsuario())
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado"));

        CompradorEntity comprador = compradorRepository.findById(dto.getIdComprador())
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + dto.getIdComprador()));

        if (dto.getCalificacion() < 1 || dto.getCalificacion() > 5) {
            throw new BadRequestException("La calificacion debe estar entre 1 y 5 estrellas");
        }

        ResenaEntity resena = ResenaEntity.builder()
                .pedido(pedido)
                .fabricante(fabricante)
                .comprador(comprador)
                .calificacion(dto.getCalificacion())
                .comentario(dto.getComentario())
                .estado("PUBLICADA")
                .fechaCreacion(LocalDateTime.now())
                .build();

        ResenaEntity guardada = resenaRepository.save(resena);

        auditoriaService.registrarEvento(
                comprador.getIdUsuario(),
                "tm_resenas",
                String.valueOf(guardada.getId()),
                "INSERT",
                null,
                "Reseña verificada registrada con " + dto.getCalificacion() + " estrellas para " + fabricante.getRazonSocial()
        );

        return convertirADto(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResenaDto> listarPorFabricante(String idFabricante) {
        return resenaRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenReputacionDto obtenerResumenFabricante(String idFabricante) {
        FabricanteEntity fab = fabricanteRepository.findById(idFabricante)
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + idFabricante));

        List<ResenaEntity> resenas = resenaRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante);
        double promedio = resenas.isEmpty() ? 0.0 :
                Math.round(resenas.stream().mapToInt(ResenaEntity::getCalificacion).average().orElse(0.0) * 100.0) / 100.0;

        return ResumenReputacionDto.builder()
                .idFabricante(fab.getIdUsuario())
                .razonSocial(fab.getRazonSocial())
                .distrito(fab.getDistrito())
                .estadoVerificacion(fab.getEstadoVerificacion())
                .promedioCalificacion(promedio)
                .totalResenas((long) resenas.size())
                .cincoEstrellas(resenas.stream().filter(r -> r.getCalificacion() == 5).count())
                .cuatroEstrellas(resenas.stream().filter(r -> r.getCalificacion() == 4).count())
                .tresEstrellas(resenas.stream().filter(r -> r.getCalificacion() == 3).count())
                .dosEstrellas(resenas.stream().filter(r -> r.getCalificacion() == 2).count())
                .unaEstrella(resenas.stream().filter(r -> r.getCalificacion() == 1).count())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResenaDto> listarTodas() {
        return resenaRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<ResenaDto> listarTodasPaginado(int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));
        return com.textilclear.backend.Dto.PageResponseDto.from(
                resenaRepository.findAllByOrderByFechaCreacionDesc(pageable),
                this::convertirADto);
    }

    private ResenaDto convertirADto(ResenaEntity entity) {
        return ResenaDto.builder()
                .id(entity.getId())
                .idPedido(entity.getPedido().getId())
                .idFabricante(entity.getFabricante().getIdUsuario())
                .idComprador(entity.getComprador().getIdUsuario())
                .nombreComprador(entity.getComprador().getNombreCompleto())
                .razonSocialFabricante(entity.getFabricante().getRazonSocial())
                .calificacion(entity.getCalificacion())
                .comentario(entity.getComentario())
                .estado(entity.getEstado())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }
}
