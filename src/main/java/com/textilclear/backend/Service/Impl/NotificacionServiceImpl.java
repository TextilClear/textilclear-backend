package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.NotificacionDto;
import com.textilclear.backend.Dto.PreferenciaNotificacionDto;
import com.textilclear.backend.Entity.NotificacionEntity;
import com.textilclear.backend.Entity.PreferenciaNotificacionEntity;
import com.textilclear.backend.Entity.UsuarioEntity;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.NotificacionRepository;
import com.textilclear.backend.Repository.PreferenciaNotificacionRepository;
import com.textilclear.backend.Repository.UsuarioRepository;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final PreferenciaNotificacionRepository preferenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional(readOnly = true)
    public List<NotificacionDto> listarPorUsuario(String idUsuario) {
        return notificacionRepository.findByUsuario_IdOrderByFechaCreacionDesc(idUsuario).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<NotificacionDto> listarPorUsuarioPaginado(String idUsuario, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));
        return com.textilclear.backend.Dto.PageResponseDto.from(
                notificacionRepository.findByUsuario_IdOrderByFechaCreacionDesc(idUsuario, pageable),
                this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public long contarNoLeidas(String idUsuario) {
        return notificacionRepository.countByUsuario_IdAndLeidaFalse(idUsuario);
    }

    @Override
    @Transactional
    public NotificacionDto marcarLeida(Long idNotificacion) {
        NotificacionEntity entity = notificacionRepository.findById(idNotificacion)
                .orElseThrow(() -> new ResourceNotFoundException("Notificacion no encontrada con ID: " + idNotificacion));
        entity.setLeida(true);
        return convertirADto(notificacionRepository.save(entity));
    }

    @Override
    @Transactional
    public void marcarTodasLeidas(String idUsuario) {
        List<NotificacionEntity> lista = notificacionRepository.findByUsuario_IdOrderByFechaCreacionDesc(idUsuario);
        for (NotificacionEntity n : lista) {
            if (!Boolean.TRUE.equals(n.getLeida())) {
                n.setLeida(true);
            }
        }
        notificacionRepository.saveAll(lista);
    }

    @Override
    @Transactional
    public PreferenciaNotificacionDto obtenerPreferencias(String idUsuario) {
        PreferenciaNotificacionEntity pref = preferenciaRepository.findById(idUsuario)
                .orElseGet(() -> {
                    usuarioRepository.findById(idUsuario)
                            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + idUsuario));
                    PreferenciaNotificacionEntity nueva = PreferenciaNotificacionEntity.builder()
                            .idUsuario(idUsuario)
                            .ofertasRelampagoActivas(true)
                            .alertasEnvioActivas(true)
                            .alertasCustodiaActivas(true)
                            .materialesInteres("Algodon Pima,Denim,Drill")
                            .fechaActualizacion(LocalDateTime.now())
                            .build();
                    return preferenciaRepository.save(nueva);
                });
        return convertirPrefADto(pref);
    }

    @Override
    @Transactional
    public PreferenciaNotificacionDto actualizarPreferencias(String idUsuario, PreferenciaNotificacionDto dto) {
        PreferenciaNotificacionEntity pref = preferenciaRepository.findById(idUsuario)
                .orElseGet(() -> PreferenciaNotificacionEntity.builder().idUsuario(idUsuario).build());

        String estadoAnterior = "OfertasRelampago=" + pref.getOfertasRelampagoActivas()
                + ", Materiales=" + pref.getMaterialesInteres();

        if (dto.getOfertasRelampagoActivas() != null) {
            pref.setOfertasRelampagoActivas(dto.getOfertasRelampagoActivas());
        }
        if (dto.getAlertasEnvioActivas() != null) {
            pref.setAlertasEnvioActivas(dto.getAlertasEnvioActivas());
        }
        if (dto.getAlertasCustodiaActivas() != null) {
            pref.setAlertasCustodiaActivas(dto.getAlertasCustodiaActivas());
        }
        if (dto.getMaterialesInteres() != null) {
            pref.setMaterialesInteres(dto.getMaterialesInteres());
        }
        pref.setFechaActualizacion(LocalDateTime.now());
        PreferenciaNotificacionEntity guardada = preferenciaRepository.save(pref);

        auditoriaService.registrarEvento(
                idUsuario,
                "tm_preferencias_notificacion",
                idUsuario,
                "UPDATE",
                estadoAnterior,
                "OfertasRelampago=" + guardada.getOfertasRelampagoActivas() + ", Materiales=" + guardada.getMaterialesInteres()
        );

        return convertirPrefADto(guardada);
    }

    @Override
    @Transactional
    public void crearNotificacion(String idUsuario, String titulo, String mensaje, String tipo, String idReferencia) {
        if (idUsuario == null || idUsuario.isBlank()) return;
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario).orElse(null);
        if (usuario == null) return;

        NotificacionEntity entity = NotificacionEntity.builder()
                .usuario(usuario)
                .titulo(titulo)
                .mensaje(mensaje)
                .tipo(tipo)
                .idReferencia(idReferencia)
                .leida(false)
                .fechaCreacion(LocalDateTime.now())
                .build();
        notificacionRepository.save(entity);
    }

    @Override
    @Transactional
    public void notificarOfertaRelampago(String material, String tituloLote, String razonSocial, String descuento, String idLote) {
        List<PreferenciaNotificacionEntity> interesados = preferenciaRepository.findByOfertasRelampagoActivasTrue();
        String matLower = material != null ? material.toLowerCase() : "";

        for (PreferenciaNotificacionEntity pref : interesados) {
            String filtros = pref.getMaterialesInteres() != null ? pref.getMaterialesInteres().toLowerCase() : "";
            boolean coincide = filtros.isBlank() || Arrays.stream(filtros.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .anyMatch(matLower::contains);

            if (coincide) {
                crearNotificacion(
                        pref.getIdUsuario(),
                        "Oferta Relampago -" + descuento + "% en " + material,
                        razonSocial + " activo un remate relampago de " + descuento + "% en \"" + tituloLote + "\". ¡Aprovecha antes que expire!",
                        "OFERTA_RELAMPAGO",
                        idLote
                );
            }
        }
    }

    private NotificacionDto convertirADto(NotificacionEntity entity) {
        return NotificacionDto.builder()
                .id(entity.getId())
                .idUsuario(entity.getUsuario().getId())
                .titulo(entity.getTitulo())
                .mensaje(entity.getMensaje())
                .tipo(entity.getTipo())
                .idReferencia(entity.getIdReferencia())
                .leida(entity.getLeida())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }

    private PreferenciaNotificacionDto convertirPrefADto(PreferenciaNotificacionEntity entity) {
        return PreferenciaNotificacionDto.builder()
                .idUsuario(entity.getIdUsuario())
                .ofertasRelampagoActivas(entity.getOfertasRelampagoActivas())
                .alertasEnvioActivas(entity.getAlertasEnvioActivas())
                .alertasCustodiaActivas(entity.getAlertasCustodiaActivas())
                .materialesInteres(entity.getMaterialesInteres())
                .fechaActualizacion(entity.getFechaActualizacion())
                .build();
    }
}
