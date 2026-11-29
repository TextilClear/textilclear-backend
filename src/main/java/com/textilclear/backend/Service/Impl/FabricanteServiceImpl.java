package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.FabricanteDto;
import com.textilclear.backend.Dto.VerificacionRucDto;
import com.textilclear.backend.Entity.FabricanteEntity;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.FabricanteRepository;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.FabricanteService;
import com.textilclear.backend.Service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FabricanteServiceImpl implements FabricanteService {

    private final FabricanteRepository fabricanteRepository;
    private final AuditoriaService auditoriaService;
    private final NotificacionService notificacionService;

    @Override
    @Transactional(readOnly = true)
    public List<FabricanteDto> listar() {
        return fabricanteRepository.findAll().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<FabricanteDto> listarPaginado(int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size),
                org.springframework.data.domain.Sort.by("razonSocial").ascending());
        return com.textilclear.backend.Dto.PageResponseDto.from(
                fabricanteRepository.findAll(pageable),
                this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public FabricanteDto obtenerPorId(String idUsuario) {
        FabricanteEntity entity = fabricanteRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + idUsuario));
        return convertirADto(entity);
    }

    @Override
    @Transactional
    public FabricanteDto actualizar(String idUsuario, FabricanteDto dto) {
        FabricanteEntity entity = fabricanteRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + idUsuario));

        String datosAnteriores = "RUC: " + entity.getRuc() + ", RazonSocial: " + entity.getRazonSocial() + ", Distrito: " + entity.getDistrito();

        entity.setRuc(dto.getRuc());
        entity.setRazonSocial(dto.getRazonSocial());
        entity.setDireccionTaller(dto.getDireccionTaller());
        entity.setDistrito(dto.getDistrito());
        if (dto.getDocumentoUrl() != null) {
            entity.setDocumentoUrl(dto.getDocumentoUrl());
        }

        FabricanteEntity guardado = fabricanteRepository.save(entity);

        auditoriaService.registrarEvento(
                idUsuario,
                "tm_fabricantes",
                idUsuario,
                "UPDATE",
                datosAnteriores,
                "RUC: " + guardado.getRuc() + ", RazonSocial: " + guardado.getRazonSocial() + ", Distrito: " + guardado.getDistrito()
        );

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public FabricanteDto solicitarVerificacion(String idUsuario, VerificacionRucDto dto) {
        FabricanteEntity entity = fabricanteRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + idUsuario));

        if ("VERIFICADO".equalsIgnoreCase(entity.getEstadoVerificacion())) {
            throw new BadRequestException("Tu taller ya se encuentra verificado. No es necesario reenviar la ficha RUC.");
        }

        if (!dto.getDocumentoUrl().startsWith("http://") && !dto.getDocumentoUrl().startsWith("https://")) {
            throw new BadRequestException("El enlace del documento o ficha RUC debe ser una URL valida (http/https)");
        }

        String estadoAnterior = entity.getEstadoVerificacion();
        entity.setDocumentoUrl(dto.getDocumentoUrl().trim());
        entity.setEstadoVerificacion("PENDIENTE");
        FabricanteEntity guardado = fabricanteRepository.save(entity);

        auditoriaService.registrarEvento(
                idUsuario,
                "tm_fabricantes",
                idUsuario,
                "UPDATE",
                "Estado anterior: " + estadoAnterior,
                "Solicitud de verificacion RUC enviada (" + guardado.getDocumentoUrl() + ")"
        );

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public FabricanteDto cambiarEstadoVerificacion(String idUsuario, String nuevoEstado) {
        FabricanteEntity entity = fabricanteRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + idUsuario));

        String normalizado = nuevoEstado.toUpperCase().trim();
        if (!normalizado.equals("VERIFICADO") && !normalizado.equals("RECHAZADO") && !normalizado.equals("PENDIENTE")) {
            throw new BadRequestException("Estado de verificacion invalido: " + nuevoEstado);
        }

        String estadoAnt = entity.getEstadoVerificacion();
        if (estadoAnt != null && estadoAnt.equalsIgnoreCase(normalizado)) {
            throw new BadRequestException("El taller ya se encuentra en estado " + normalizado);
        }
        entity.setEstadoVerificacion(normalizado);
        FabricanteEntity guardado = fabricanteRepository.save(entity);

        auditoriaService.registrarEvento(
                idUsuario,
                "tm_fabricantes",
                idUsuario,
                "UPDATE",
                "Estado verificacion anterior: " + estadoAnt,
                "Nuevo estado verificacion: " + normalizado
        );

        notificacionService.crearNotificacion(
                idUsuario,
                "VERIFICADO".equals(normalizado) ? "Taller Verificado con Insignia SUNAT" : "Revision de Verificacion RUC",
                "VERIFICADO".equals(normalizado)
                        ? "Tu taller " + guardado.getRazonSocial() + " recibio la insignia de Vendedor Verificado."
                        : "El estado de verificacion de tu ficha RUC fue actualizado a " + normalizado + ".",
                "VERIFICACION",
                idUsuario
        );

        return convertirADto(guardado);
    }

    private FabricanteDto convertirADto(FabricanteEntity entity) {
        return FabricanteDto.builder()
                .idUsuario(entity.getIdUsuario())
                .ruc(entity.getRuc())
                .razonSocial(entity.getRazonSocial())
                .direccionTaller(entity.getDireccionTaller())
                .distrito(entity.getDistrito())
                .estadoVerificacion(entity.getEstadoVerificacion())
                .documentoUrl(entity.getDocumentoUrl())
                .estado(entity.getEstado())
                .build();
    }
}
