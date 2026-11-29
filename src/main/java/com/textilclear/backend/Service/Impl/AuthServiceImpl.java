package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.AuthResponseDto;
import com.textilclear.backend.Dto.LoginRequestDto;
import com.textilclear.backend.Dto.RegisterRequestDto;
import com.textilclear.backend.Entity.CompradorEntity;
import com.textilclear.backend.Entity.FabricanteEntity;
import com.textilclear.backend.Entity.PreferenciaNotificacionEntity;
import com.textilclear.backend.Entity.UsuarioEntity;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.CompradorRepository;
import com.textilclear.backend.Repository.FabricanteRepository;
import com.textilclear.backend.Repository.PreferenciaNotificacionRepository;
import com.textilclear.backend.Repository.UsuarioRepository;
import com.textilclear.backend.Security.JwtUtil;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final FabricanteRepository fabricanteRepository;
    private final CompradorRepository compradorRepository;
    private final PreferenciaNotificacionRepository preferenciaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuditoriaService auditoriaService;
    private final MessageSource messageSource;

    @Override
    @Transactional
    public AuthResponseDto registrar(RegisterRequestDto request) {
        String correo = request.getCorreo().toLowerCase().trim();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new BadRequestException(msg("auth.email.exists", correo));
        }

        String rol = request.getRol().toUpperCase().trim();
        if (!rol.equals("FABRICANTE") && !rol.equals("COMPRADOR") && !rol.equals("CONDUCTOR") && !rol.equals("ADMIN")) {
            throw new BadRequestException("Rol invalido. Valores permitidos: FABRICANTE, COMPRADOR, CONDUCTOR, ADMIN");
        }

        String userId = UUID.randomUUID().toString();
        UsuarioEntity usuario = UsuarioEntity.builder()
                .id(userId)
                .correo(correo)
                .contrasenaHash(passwordEncoder.encode(request.getContrasena()))
                .telefono(request.getTelefono())
                .rol(rol)
                .estado("ACTIVO")
                .fechaCreacion(LocalDateTime.now())
                .build();

        usuario = usuarioRepository.save(usuario);

        String nombreVisible = correo;
        String distrito = null;
        String estadoVerif = null;

        if ("FABRICANTE".equals(rol)) {
            String ruc = (request.getRuc() != null && request.getRuc().matches("^[0-9]{11}$"))
                    ? request.getRuc()
                    : String.format("20%09d", Math.abs(userId.hashCode()) % 1_000_000_000);
            if (fabricanteRepository.findByRuc(ruc).isPresent()) {
                throw new BadRequestException("El RUC ya se encuentra registrado: " + ruc);
            }
            FabricanteEntity fabricante = FabricanteEntity.builder()
                    .idUsuario(userId)
                    .ruc(ruc)
                    .razonSocial(request.getRazonSocial() != null && !request.getRazonSocial().isBlank()
                            ? request.getRazonSocial().trim() : "Taller Textil " + ruc.substring(7))
                    .direccionTaller(request.getDireccionTaller() != null && !request.getDireccionTaller().isBlank()
                            ? request.getDireccionTaller().trim() : "Jr. Gamarra 123")
                    .distrito(request.getDistrito() != null && !request.getDistrito().isBlank()
                            ? request.getDistrito().trim() : "La Victoria")
                    .estadoVerificacion("PENDIENTE")
                    .documentoUrl(request.getDocumentoUrl())
                    .estado("ACTIVO")
                    .build();
            fabricanteRepository.save(fabricante);
            nombreVisible = fabricante.getRazonSocial();
            distrito = fabricante.getDistrito();
            estadoVerif = fabricante.getEstadoVerificacion();
        } else if ("COMPRADOR".equals(rol)) {
            CompradorEntity comprador = CompradorEntity.builder()
                    .idUsuario(userId)
                    .nombreCompleto(request.getNombreCompleto() != null && !request.getNombreCompleto().isBlank()
                            ? request.getNombreCompleto().trim() : "Comprador Textil")
                    .dniORuc(request.getDniORuc() != null && request.getDniORuc().matches("^[0-9]{8,11}$")
                            ? request.getDniORuc() : "76543210")
                    .direccionEntrega(request.getDireccionEntrega() != null && !request.getDireccionEntrega().isBlank()
                            ? request.getDireccionEntrega().trim() : "Av. Javier Prado 456, Lima")
                    .estado("ACTIVO")
                    .build();
            compradorRepository.save(comprador);
            nombreVisible = comprador.getNombreCompleto();
        }

        preferenciaRepository.save(PreferenciaNotificacionEntity.builder()
                .idUsuario(userId)
                .ofertasRelampagoActivas(true)
                .alertasEnvioActivas(true)
                .alertasCustodiaActivas(true)
                .materialesInteres("Algodon Pima,Denim,Drill")
                .fechaActualizacion(LocalDateTime.now())
                .build());

        auditoriaService.registrarEvento(
                usuario.getId(),
                "tm_usuarios",
                usuario.getId(),
                "INSERT",
                null,
                "Usuario registrado con rol " + usuario.getRol() + " (" + correo + ")"
        );

        String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol(), usuario.getId());

        return AuthResponseDto.builder()
                .token(token)
                .tipoToken("Bearer")
                .idUsuario(usuario.getId())
                .correo(usuario.getCorreo())
                .rol(usuario.getRol())
                .nombreVisible(nombreVisible)
                .distrito(distrito)
                .estadoVerificacion(estadoVerif)
                .mensaje(msg("auth.register.success"))
                .build();
    }

    @Override
    @Transactional
    public AuthResponseDto login(LoginRequestDto request) {
        UsuarioEntity usuario = usuarioRepository.findByCorreo(request.getCorreo().toLowerCase().trim())
                .orElseThrow(() -> new BadRequestException(msg("auth.credentials.invalid")));

        if (!passwordEncoder.matches(request.getContrasena(), usuario.getContrasenaHash())) {
            throw new BadRequestException(msg("auth.credentials.invalid"));
        }

        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            throw new BadRequestException(msg("auth.account.inactive"));
        }

        auditoriaService.registrarEvento(
                usuario.getId(),
                "tm_usuarios",
                usuario.getId(),
                "LOGIN",
                null,
                "Inicio de sesion JWT exitoso (" + usuario.getRol() + ")"
        );

        String token = jwtUtil.generarToken(usuario.getCorreo(), usuario.getRol(), usuario.getId());
        return construirRespuestaPerfil(usuario, token, msg("auth.login.success"));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDto obtenerPerfilActual(String correo) {
        UsuarioEntity usuario = obtenerUsuarioPorCorreo(correo);
        return construirRespuestaPerfil(usuario, null, "Perfil autenticado");
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioEntity obtenerUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo.toLowerCase().trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con correo: " + correo));
    }

    private AuthResponseDto construirRespuestaPerfil(UsuarioEntity usuario, String token, String mensaje) {
        String nombreVisible = usuario.getCorreo();
        String distrito = null;
        String estadoVerif = null;

        if ("FABRICANTE".equalsIgnoreCase(usuario.getRol())) {
            var fabOpt = fabricanteRepository.findById(usuario.getId());
            if (fabOpt.isPresent()) {
                nombreVisible = fabOpt.get().getRazonSocial();
                distrito = fabOpt.get().getDistrito();
                estadoVerif = fabOpt.get().getEstadoVerificacion();
            }
        } else if ("COMPRADOR".equalsIgnoreCase(usuario.getRol())) {
            var compOpt = compradorRepository.findById(usuario.getId());
            if (compOpt.isPresent()) {
                nombreVisible = compOpt.get().getNombreCompleto();
            }
        } else if ("ADMIN".equalsIgnoreCase(usuario.getRol())) {
            nombreVisible = "Administrador TextilClear";
        } else if ("CONDUCTOR".equalsIgnoreCase(usuario.getRol())) {
            nombreVisible = "Repartidor Logistica Lima";
        }

        return AuthResponseDto.builder()
                .token(token)
                .tipoToken(token != null ? "Bearer" : null)
                .idUsuario(usuario.getId())
                .correo(usuario.getCorreo())
                .rol(usuario.getRol())
                .nombreVisible(nombreVisible)
                .distrito(distrito)
                .estadoVerificacion(estadoVerif)
                .mensaje(mensaje)
                .build();
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, key, LocaleContextHolder.getLocale());
    }
}
