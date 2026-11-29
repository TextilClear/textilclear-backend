package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.AuditoriaDto;
import com.textilclear.backend.Entity.AuditoriaEntity;
import com.textilclear.backend.Entity.UsuarioEntity;
import com.textilclear.backend.Repository.AuditoriaRepository;
import com.textilclear.backend.Repository.UsuarioRepository;
import com.textilclear.backend.Security.ClientIpResolver;
import com.textilclear.backend.Service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
    @RequiredArgsConstructor
public class AuditoriaServiceImpl implements AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClientIpResolver clientIpResolver;

    @Override
    @Transactional
    public AuditoriaEntity registrar(String idUsuario, String tabla, String idRegistro, String tipoOperacion,
                                     String datosAnteriores, String datosNuevos, String ip) {
        UsuarioEntity usuario = null;
        if (idUsuario != null && !idUsuario.isBlank()) {
            usuario = usuarioRepository.findById(idUsuario).orElse(null);
        }

        String resolvedIp = (ip != null && !ip.isBlank() && !"127.0.0.1".equals(ip))
                ? ip
                : clientIpResolver.obtenerIpActual();

        AuditoriaEntity auditoria = AuditoriaEntity.builder()
                .usuario(usuario)
                .nombreTabla(tabla)
                .idRegistroAfectado(idRegistro != null ? idRegistro : "N/A")
                .tipoOperacion(tipoOperacion.toUpperCase())
                .datosAnteriores(datosAnteriores)
                .datosNuevos(datosNuevos)
                .direccionIp(resolvedIp)
                .estado("EXITOSO")
                .fechaHora(LocalDateTime.now())
                .build();

        log.info("[AUDIT-REPO] tabla={} op={} registro={} ip={}", tabla, tipoOperacion, idRegistro, resolvedIp);
        return auditoriaRepository.save(auditoria);
    }

    @Override
    @Transactional
    public AuditoriaEntity registrarEvento(String idUsuario, String tabla, String idRegistro, String tipoOperacion,
                                           String datosAnteriores, String datosNuevos) {
        return registrar(idUsuario, tabla, idRegistro, tipoOperacion, datosAnteriores, datosNuevos, clientIpResolver.obtenerIpActual());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorTabla(String tabla) {
        return auditoriaRepository.findByNombreTablaOrderByFechaHoraDesc(tabla).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorRegistro(String tabla, String idRegistro) {
        return auditoriaRepository.findByNombreTablaAndIdRegistroAfectadoOrderByFechaHoraDesc(tabla, idRegistro).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorUsuario(String idUsuario) {
        return auditoriaRepository.findByUsuario_IdOrderByFechaHoraDesc(idUsuario).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarPorOperacion(String tipoOperacion) {
        return auditoriaRepository.findByTipoOperacionOrderByFechaHoraDesc(tipoOperacion.toUpperCase()).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaDto> listarTodos() {
        return auditoriaRepository.findAllByOrderByFechaHoraDesc().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<AuditoriaDto> listarPaginado(String tabla, String tipoOperacion, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));

        boolean hasTabla = tabla != null && !tabla.isBlank();
        boolean hasOp = tipoOperacion != null && !tipoOperacion.isBlank();

        org.springframework.data.domain.Page<AuditoriaEntity> result;
        if (hasTabla && hasOp) {
            result = auditoriaRepository.findByNombreTablaAndTipoOperacionOrderByFechaHoraDesc(
                    tabla.trim(), tipoOperacion.trim().toUpperCase(), pageable);
        } else if (hasTabla) {
            result = auditoriaRepository.findByNombreTablaOrderByFechaHoraDesc(tabla.trim(), pageable);
        } else if (hasOp) {
            result = auditoriaRepository.findByTipoOperacionOrderByFechaHoraDesc(tipoOperacion.trim().toUpperCase(), pageable);
        } else {
            result = auditoriaRepository.findAllByOrderByFechaHoraDesc(pageable);
        }
        return com.textilclear.backend.Dto.PageResponseDto.from(result, this::convertirADto);
    }

    private AuditoriaDto convertirADto(AuditoriaEntity entity) {
        return AuditoriaDto.builder()
                .id(entity.getId())
                .idUsuario(entity.getUsuario() != null ? entity.getUsuario().getId() : null)
                .correoUsuario(entity.getUsuario() != null ? entity.getUsuario().getCorreo() : "SISTEMA")
                .nombreTabla(entity.getNombreTabla())
                .idRegistroAfectado(entity.getIdRegistroAfectado())
                .tipoOperacion(entity.getTipoOperacion())
                .datosAnteriores(entity.getDatosAnteriores())
                .datosNuevos(entity.getDatosNuevos())
                .direccionIp(entity.getDireccionIp())
                .estado(entity.getEstado())
                .fechaHora(entity.getFechaHora())
                .build();
    }
}
