package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.MensajeContactoDto;
import com.textilclear.backend.Entity.MensajeContactoEntity;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.MensajeContactoRepository;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.ContactoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContactoServiceImpl implements ContactoService {

    private final MensajeContactoRepository contactoRepository;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional
    public MensajeContactoDto registrarMensaje(MensajeContactoDto dto) {
        MensajeContactoEntity entity = MensajeContactoEntity.builder()
                .nombre(dto.getNombre().trim())
                .correo(dto.getCorreo().trim().toLowerCase())
                .asunto(dto.getAsunto().trim())
                .mensaje(dto.getMensaje().trim())
                .estado("PENDIENTE")
                .fechaCreacion(LocalDateTime.now())
                .build();

        MensajeContactoEntity guardado = contactoRepository.save(entity);

        auditoriaService.registrarEvento(
                null,
                "tm_mensajes_contacto",
                String.valueOf(guardado.getId()),
                "INSERT",
                null,
                "Mensaje de contacto desde Landing Page de " + guardado.getCorreo() + " (" + guardado.getAsunto() + ")"
        );

        return convertirADto(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MensajeContactoDto> listarMensajes() {
        return contactoRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MensajeContactoDto marcarAtendido(Long id) {
        MensajeContactoEntity entity = contactoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mensaje de contacto no encontrado con ID: " + id));
        String ant = entity.getEstado();
        entity.setEstado("ATENDIDO");
        MensajeContactoEntity guardado = contactoRepository.save(entity);

        auditoriaService.registrarEvento(
                null,
                "tm_mensajes_contacto",
                String.valueOf(id),
                "UPDATE",
                "Estado: " + ant,
                "Estado: ATENDIDO"
        );
        return convertirADto(guardado);
    }

    private MensajeContactoDto convertirADto(MensajeContactoEntity e) {
        return MensajeContactoDto.builder()
                .id(e.getId())
                .nombre(e.getNombre())
                .correo(e.getCorreo())
                .asunto(e.getAsunto())
                .mensaje(e.getMensaje())
                .estado(e.getEstado())
                .fechaCreacion(e.getFechaCreacion())
                .build();
    }
}
