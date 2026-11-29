package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.PedidoRequestDto;
import com.textilclear.backend.Dto.PedidoResponseDto;
import com.textilclear.backend.Entity.*;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.*;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.NotificacionService;
import com.textilclear.backend.Service.PedidoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CompradorRepository compradorRepository;
    private final LoteRepository loteRepository;
    private final OfertaRelampagoRepository ofertaRepository;
    private final TransaccionCustodiaRepository custodiaRepository;
    private final ResenaRepository resenaRepository;
    private final AuditoriaService auditoriaService;
    private final NotificacionService notificacionService;

    @Override
    @Transactional
    public PedidoResponseDto crearPedido(PedidoRequestDto dto) {
        CompradorEntity comprador = compradorRepository.findById(dto.getIdComprador())
                .orElseThrow(() -> new ResourceNotFoundException("Comprador no encontrado con ID: " + dto.getIdComprador()));

        LoteEntity lote = loteRepository.findById(dto.getIdLote())
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con ID: " + dto.getIdLote()));

        if (!"DISPONIBLE".equalsIgnoreCase(lote.getEstado())) {
            throw new BadRequestException("El lote no se encuentra disponible para compra (Estado actual: " + lote.getEstado() + ")");
        }

        BigDecimal precioUnitario = lote.getPrecioUnitario();

        var ofertaOpt = ofertaRepository.findFirstByLote_IdAndEstadoOrderByIdDesc(lote.getId(), "ACTIVA");
        if (ofertaOpt.isPresent()) {
            OfertaRelampagoEntity oferta = ofertaOpt.get();
            if (oferta.getFechaExpiracion().isAfter(LocalDateTime.now())) {
                BigDecimal factor = BigDecimal.ONE.subtract(oferta.getPorcentajeDescuento().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
                precioUnitario = precioUnitario.multiply(factor).setScale(2, RoundingMode.HALF_UP);
                log.info("Aplicando descuento de oferta relampago de {}%", oferta.getPorcentajeDescuento());
            }
        }

        BigDecimal costoEnvio = dto.getCostoEnvio() != null ? dto.getCostoEnvio() : BigDecimal.valueOf(18.00);
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(lote.getCantidad()));
        BigDecimal montoTotal = subtotal.add(costoEnvio).setScale(2, RoundingMode.HALF_UP);

        String idPedido = UUID.randomUUID().toString();
        PedidoEntity pedido = PedidoEntity.builder()
                .id(idPedido)
                .comprador(comprador)
                .lote(lote)
                .direccionEnvio(dto.getDireccionEnvio().trim())
                .costoEnvio(costoEnvio)
                .montoTotal(montoTotal)
                .estado("EN_CUSTODIA")
                .fechaCreacion(LocalDateTime.now())
                .build();

        PedidoEntity pedidoGuardado = pedidoRepository.save(pedido);

        TransaccionCustodiaEntity custodia = TransaccionCustodiaEntity.builder()
                .id(UUID.randomUUID().toString())
                .pedido(pedidoGuardado)
                .montoRetenido(montoTotal)
                .estado("RETENIDO")
                .referenciaPasarela("TXCUSTODIA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .build();
        custodiaRepository.save(custodia);

        lote.setEstado("RESERVADO");
        loteRepository.save(lote);

        auditoriaService.registrarEvento(
                comprador.getIdUsuario(),
                "tm_pedidos",
                idPedido,
                "INSERT",
                null,
                "Pedido creado con custodia Escrow " + custodia.getReferenciaPasarela() + " por S/ " + montoTotal
        );

        notificacionService.crearNotificacion(
                lote.getFabricante().getIdUsuario(),
                "Nueva orden con pago en custodia",
                comprador.getNombreCompleto() + " adquirio \"" + lote.getTitulo() + "\" por S/ " + montoTotal + ". Fondos retenidos de forma segura.",
                "CUSTODIA",
                idPedido
        );

        return convertirADto(pedidoGuardado, custodia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPedidos() {
        return pedidoRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(this::convertirADtoSinCustodiaExplicita)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorComprador(String idComprador) {
        return pedidoRepository.findByComprador_IdUsuarioOrderByFechaCreacionDesc(idComprador).stream()
                .map(this::convertirADtoSinCustodiaExplicita)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDto> listarPorFabricante(String idFabricante) {
        return pedidoRepository.findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante).stream()
                .map(this::convertirADtoSinCustodiaExplicita)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<PedidoResponseDto> listarPaginado(String idComprador, String idFabricante, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));

        org.springframework.data.domain.Page<PedidoEntity> result;
        if (idComprador != null && !idComprador.isBlank()) {
            result = pedidoRepository.findByComprador_IdUsuarioOrderByFechaCreacionDesc(idComprador, pageable);
        } else if (idFabricante != null && !idFabricante.isBlank()) {
            result = pedidoRepository.findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante, pageable);
        } else {
            result = pedidoRepository.findAllByOrderByFechaCreacionDesc(pageable);
        }
        return com.textilclear.backend.Dto.PageResponseDto.from(result, this::convertirADtoSinCustodiaExplicita);
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponseDto obtenerPorId(String id) {
        PedidoEntity pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + id));
        return convertirADtoSinCustodiaExplicita(pedido);
    }

    @Override
    @Transactional
    public PedidoResponseDto confirmarEntrega(String idPedido) {
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + idPedido));

        if ("ENTREGADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("El pedido ya fue marcado como entregado");
        }
        if ("CANCELADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("No se puede confirmar un pedido cancelado");
        }

        String estadoAnterior = pedido.getEstado();
        pedido.setEstado("ENTREGADO");
        PedidoEntity pedidoActualizado = pedidoRepository.save(pedido);

        TransaccionCustodiaEntity custodia = custodiaRepository.findByPedido_Id(idPedido).orElse(null);
        if (custodia != null) {
            custodia.setEstado("LIBERADO");
            custodia.setFechaLiberacion(LocalDateTime.now());
            custodiaRepository.save(custodia);
        }

        LoteEntity lote = pedido.getLote();
        lote.setEstado("VENDIDO");
        loteRepository.save(lote);

        auditoriaService.registrarEvento(
                pedido.getComprador().getIdUsuario(),
                "tm_pedidos",
                idPedido,
                "UPDATE",
                "Estado anterior: " + estadoAnterior,
                "Entrega confirmada -> ENTREGADO y fondos Escrow liberados al fabricante"
        );

        notificacionService.crearNotificacion(
                lote.getFabricante().getIdUsuario(),
                "Fondos Escrow liberados a tu cuenta",
                "El comprador confirmo la recepcion de \"" + lote.getTitulo() + "\". Se liberaron S/ " + pedido.getMontoTotal() + ".",
                "CUSTODIA",
                idPedido
        );

        return convertirADto(pedidoActualizado, custodia);
    }

    @Override
    @Transactional
    public PedidoResponseDto cancelarPedido(String idPedido) {
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + idPedido));

        if (!"EN_CUSTODIA".equalsIgnoreCase(pedido.getEstado()) && !"EN_ESPERA_PAGO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("Solo se pueden cancelar pedidos en estado EN_CUSTODIA antes del despacho (Estado actual: " + pedido.getEstado() + ")");
        }

        String estadoAnterior = pedido.getEstado();
        pedido.setEstado("CANCELADO");
        PedidoEntity pedidoActualizado = pedidoRepository.save(pedido);

        TransaccionCustodiaEntity custodia = custodiaRepository.findByPedido_Id(idPedido).orElse(null);
        if (custodia != null) {
            custodia.setEstado("REEMBOLSADO");
            custodia.setFechaLiberacion(LocalDateTime.now());
            custodiaRepository.save(custodia);
        }

        LoteEntity lote = pedido.getLote();
        lote.setEstado("DISPONIBLE");
        loteRepository.save(lote);

        auditoriaService.registrarEvento(
                pedido.getComprador().getIdUsuario(),
                "tm_pedidos",
                idPedido,
                "UPDATE",
                "Estado anterior: " + estadoAnterior,
                "Pedido cancelado antes de despacho -> Fondos reembolsados al comprador y lote reactivado"
        );

        notificacionService.crearNotificacion(
                pedido.getComprador().getIdUsuario(),
                "Reembolso Escrow procesado",
                "Tu pedido de \"" + lote.getTitulo() + "\" fue cancelado antes del envio. Se reembolsaron S/ " + pedido.getMontoTotal() + ".",
                "CUSTODIA",
                idPedido
        );

        return convertirADto(pedidoActualizado, custodia);
    }

    @Override
    @Transactional
    public PedidoResponseDto abrirDisputa(String idPedido, String motivo) {
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + idPedido));

        if ("ENTREGADO".equalsIgnoreCase(pedido.getEstado()) || "CANCELADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("No se puede abrir disputa sobre un pedido en estado " + pedido.getEstado());
        }

        String estadoAnterior = pedido.getEstado();
        pedido.setEstado("DISPUTADO");
        PedidoEntity pedidoActualizado = pedidoRepository.save(pedido);

        TransaccionCustodiaEntity custodia = custodiaRepository.findByPedido_Id(idPedido).orElse(null);

        auditoriaService.registrarEvento(
                pedido.getComprador().getIdUsuario(),
                "tm_pedidos",
                idPedido,
                "UPDATE",
                "Estado previo: " + estadoAnterior,
                "Disputa iniciada: " + motivo + ". Fondos congelados en custodia."
        );

        notificacionService.crearNotificacion(
                pedido.getLote().getFabricante().getIdUsuario(),
                "Disputa abierta en pedido",
                "Se abrio un reporte en el pedido de \"" + pedido.getLote().getTitulo() + "\": " + motivo,
                "PEDIDO",
                idPedido
        );

        return convertirADto(pedidoActualizado, custodia);
    }

    @Override
    @Transactional
    public PedidoResponseDto resolverDisputa(String idPedido, String resolucion) {
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + idPedido));

        if (!"DISPUTADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("El pedido no se encuentra en estado DISPUTADO");
        }

        String res = resolucion.toUpperCase().trim();
        TransaccionCustodiaEntity custodia = custodiaRepository.findByPedido_Id(idPedido).orElse(null);
        LoteEntity lote = pedido.getLote();

        if ("REEMBOLSAR".equals(res)) {
            pedido.setEstado("CANCELADO");
            if (custodia != null) {
                custodia.setEstado("REEMBOLSADO");
                custodia.setFechaLiberacion(LocalDateTime.now());
                custodiaRepository.save(custodia);
            }
            lote.setEstado("DISPONIBLE");
            loteRepository.save(lote);
        } else if ("LIBERAR".equals(res)) {
            pedido.setEstado("ENTREGADO");
            if (custodia != null) {
                custodia.setEstado("LIBERADO");
                custodia.setFechaLiberacion(LocalDateTime.now());
                custodiaRepository.save(custodia);
            }
            lote.setEstado("VENDIDO");
            loteRepository.save(lote);
        } else {
            throw new BadRequestException("Resolucion invalida. Use REEMBOLSAR o LIBERAR");
        }

        PedidoEntity guardado = pedidoRepository.save(pedido);

        auditoriaService.registrarEvento(
                null,
                "tm_pedidos",
                idPedido,
                "UPDATE",
                "Estado previo: DISPUTADO",
                "Disputa resuelta con decision " + res + " -> Estado final: " + guardado.getEstado()
        );

        return convertirADto(guardado, custodia);
    }

    private PedidoResponseDto convertirADtoSinCustodiaExplicita(PedidoEntity pedido) {
        TransaccionCustodiaEntity custodia = custodiaRepository.findByPedido_Id(pedido.getId()).orElse(null);
        return convertirADto(pedido, custodia);
    }

    private PedidoResponseDto convertirADto(PedidoEntity pedido, TransaccionCustodiaEntity custodia) {
        return PedidoResponseDto.builder()
                .id(pedido.getId())
                .idComprador(pedido.getComprador().getIdUsuario())
                .nombreComprador(pedido.getComprador().getNombreCompleto())
                .idFabricante(pedido.getLote().getFabricante().getIdUsuario())
                .idLote(pedido.getLote().getId())
                .tituloLote(pedido.getLote().getTitulo())
                .materialLote(pedido.getLote().getMaterial())
                .cantidadLote(pedido.getLote().getCantidad())
                .razonSocialFabricante(pedido.getLote().getFabricante().getRazonSocial())
                .distritoFabricante(pedido.getLote().getFabricante().getDistrito())
                .direccionEnvio(pedido.getDireccionEnvio())
                .costoEnvio(pedido.getCostoEnvio())
                .montoTotal(pedido.getMontoTotal())
                .estado(pedido.getEstado())
                .fechaCreacion(pedido.getFechaCreacion())
                .estadoCustodia(custodia != null ? custodia.getEstado() : "NO_ASIGNADA")
                .referenciaPasarela(custodia != null ? custodia.getReferenciaPasarela() : null)
                .tieneResena(resenaRepository.existsByPedido_Id(pedido.getId()))
                .build();
    }
}
