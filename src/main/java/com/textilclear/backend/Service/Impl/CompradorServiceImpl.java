package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.CompradorDto;
import com.textilclear.backend.Entity.CompradorEntity;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.CompradorRepository;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.CompradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompradorServiceImpl implements CompradorService {

    private final CompradorRepository compradorRepository;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional(readOnly = true)
    public List<CompradorDto> listar() {
        return compradorRepository.findAll().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CompradorDto obtenerPorId(String idUsuario) {
        CompradorEntity entity = compradorRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + idUsuario));
        return convertirADto(entity);
    }

    @Override
    @Transactional
    public CompradorDto actualizar(String idUsuario, CompradorDto dto) {
        CompradorEntity entity = compradorRepository.findById(idUsuario)
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + idUsuario));

        String ant = "Nombre: " + entity.getNombreCompleto() + ", Direccion: " + entity.getDireccionEntrega();

        entity.setNombreCompleto(dto.getNombreCompleto().trim());
        entity.setDniORuc(dto.getDniORuc().trim());
        entity.setDireccionEntrega(dto.getDireccionEntrega().trim());
        CompradorEntity guardado = compradorRepository.save(entity);

        auditoriaService.registrarEvento(
                idUsuario,
                "tm_compradores",
                idUsuario,
                "UPDATE",
                ant,
                "Nombre: " + guardado.getNombreCompleto() + ", Direccion: " + guardado.getDireccionEntrega()
        );

        return convertirADto(guardado);
    }

    private CompradorDto convertirADto(CompradorEntity entity) {
        return CompradorDto.builder()
                .idUsuario(entity.getIdUsuario())
                .nombreCompleto(entity.getNombreCompleto())
                .dniORuc(entity.getDniORuc())
                .direccionEntrega(entity.getDireccionEntrega())
                .estado(entity.getEstado())
                .build();
    }
}
