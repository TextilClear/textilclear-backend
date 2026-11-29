package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.*;
import com.textilclear.backend.Entity.*;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.*;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.ExternalApiService;
import com.textilclear.backend.Service.LogisticaService;
import com.textilclear.backend.Service.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogisticaServiceImpl implements LogisticaService {

    @Value("${textilclear.maps.hub-address:Jr. Gamarra 840, La Victoria, Lima, Peru}")
    private String hubAddress;

    private final RutaDespachoRepository rutaRepository;
    private final ParadaEntregaRepository paradaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;
    private final AuditoriaService auditoriaService;
    private final ExternalApiService externalApiService;
    private final NotificacionService notificacionService;

    @Override
    @Transactional
    public RutaDespachoDto crearRuta(RutaDespachoDto dto) {
        UsuarioEntity conductor = usuarioRepository.findById(dto.getIdConductor())
                .orElseThrow(() -> new ResourceNotFoundException("Conductor no encontrado con ID: " + dto.getIdConductor()));

        LocalDate fecha = dto.getFechaAsignada() != null ? dto.getFechaAsignada() : LocalDate.now();
        boolean yaActiva = rutaRepository.findAll().stream()
                .anyMatch(r -> r.getConductor().getId().equals(conductor.getId())
                        && fecha.equals(r.getFechaAsignada())
                        && ("PLANIFICADA".equalsIgnoreCase(r.getEstado()) || "EN_PROCESO".equalsIgnoreCase(r.getEstado())));
        if (yaActiva) {
            throw new BadRequestException("Ya existe una hoja de ruta activa para este conductor en la fecha " + fecha);
        }

        RutaDespachoEntity ruta = RutaDespachoEntity.builder()
                .conductor(conductor)
                .fechaAsignada(fecha)
                .estado("PLANIFICADA")
                .build();

        RutaDespachoEntity guardada = rutaRepository.save(ruta);

        auditoriaService.registrarEvento(
                conductor.getId(),
                "tm_rutas_despacho",
                String.valueOf(guardada.getId()),
                "INSERT",
                null,
                "Ruta de despacho creada para fecha: " + guardada.getFechaAsignada()
        );

        return convertirADto(guardada);
    }

    @Override
    @Transactional
    public ParadaEntregaDto agregarParada(Long idRuta, ParadaEntregaDto dto) {
        RutaDespachoEntity ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada con ID: " + idRuta));

        if ("COMPLETADA".equalsIgnoreCase(ruta.getEstado()) || "CANCELADA".equalsIgnoreCase(ruta.getEstado())) {
            throw new BadRequestException("No se pueden agregar paradas a una ruta en estado " + ruta.getEstado());
        }

        PedidoEntity pedido = pedidoRepository.findById(dto.getIdPedido())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + dto.getIdPedido()));

        if ("ENTREGADO".equalsIgnoreCase(pedido.getEstado()) || "CANCELADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new BadRequestException("No se puede asignar a ruta un pedido en estado " + pedido.getEstado());
        }

        List<ParadaEntregaEntity> existentes = paradaRepository.findByRuta_IdOrderBySecuenciaParadaAsc(idRuta);
        boolean duplicado = existentes.stream()
                .anyMatch(p -> p.getPedido().getId().equals(pedido.getId())
                        && !"REPROGRAMADO".equalsIgnoreCase(p.getEstado())
                        && !"FALLIDO".equalsIgnoreCase(p.getEstado()));
        if (duplicado) {
            throw new BadRequestException("Este pedido ya se encuentra asignado a la Ruta #" + idRuta);
        }

        int nextSeq = existentes.size() + 1;

        ParadaEntregaEntity parada = ParadaEntregaEntity.builder()
                .ruta(ruta)
                .pedido(pedido)
                .secuenciaParada(dto.getSecuenciaParada() != null ? dto.getSecuenciaParada() : nextSeq)
                .estado("PENDIENTE")
                .build();

        ParadaEntregaEntity guardada = paradaRepository.save(parada);

        if ("PLANIFICADA".equalsIgnoreCase(ruta.getEstado())) {
            ruta.setEstado("EN_PROCESO");
            rutaRepository.save(ruta);
        }

        if ("EN_CUSTODIA".equalsIgnoreCase(pedido.getEstado())) {
            pedido.setEstado("EN_CAMINO");
            pedidoRepository.save(pedido);
        }

        auditoriaService.registrarEvento(
                ruta.getConductor().getId(),
                "tm_paradas_entrega",
                String.valueOf(guardada.getId()),
                "INSERT",
                null,
                "Parada #" + guardada.getSecuenciaParada() + " agregada a ruta " + idRuta + " (Pedido: " + pedido.getId() + ")"
        );

        notificacionService.crearNotificacion(
                pedido.getComprador().getIdUsuario(),
                "Tu lote salio a despacho en Lima",
                "Tu pedido de \"" + pedido.getLote().getTitulo() + "\" fue asignado a la Ruta #" + idRuta + " (Parada " + guardada.getSecuenciaParada() + ").",
                "ENVIO",
                pedido.getId()
        );

        return convertirParadaADto(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RutaDespachoDto> listarRutas() {
        return rutaRepository.findAll().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RutaDespachoDto obtenerRuta(Long id) {
        RutaDespachoEntity ruta = rutaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada con ID: " + id));
        return convertirADto(ruta);
    }

    @Override
    @Transactional
    public ParadaEntregaDto actualizarEstadoParada(Long idParada, String nuevoEstado) {
        ParadaEntregaEntity parada = paradaRepository.findById(idParada)
                .orElseThrow(() -> new ResourceNotFoundException("Parada no encontrada con ID: " + idParada));

        String normalizado = nuevoEstado.toUpperCase().trim();
        if (!normalizado.equals("PENDIENTE") && !normalizado.equals("ENTREGADO")
                && !normalizado.equals("REPROGRAMADO") && !normalizado.equals("FALLIDO")) {
            throw new BadRequestException("Estado de parada invalido: " + nuevoEstado);
        }

        String anterior = parada.getEstado();
        if (anterior.equalsIgnoreCase(normalizado)) {
            throw new BadRequestException("La parada ya se encuentra en estado " + normalizado);
        }
        if ("ENTREGADO".equalsIgnoreCase(anterior)) {
            throw new BadRequestException("No se puede modificar una parada que ya fue marcada como ENTREGADO");
        }

        parada.setEstado(normalizado);
        ParadaEntregaEntity guardada = paradaRepository.save(parada);

        // Si todas las paradas activas de la ruta ya fueron entregadas, cerrar la ruta como COMPLETADA
        List<ParadaEntregaEntity> todas = paradaRepository.findByRuta_IdOrderBySecuenciaParadaAsc(parada.getRuta().getId());
        boolean quedanPendientes = todas.stream().anyMatch(p -> "PENDIENTE".equalsIgnoreCase(p.getEstado()));
        if (!quedanPendientes && !todas.isEmpty()) {
            RutaDespachoEntity ruta = parada.getRuta();
            ruta.setEstado("COMPLETADA");
            rutaRepository.save(ruta);
        }

        auditoriaService.registrarEvento(
                parada.getRuta().getConductor().getId(),
                "tm_paradas_entrega",
                String.valueOf(idParada),
                "UPDATE",
                "Estado anterior: " + anterior,
                "Nuevo estado parada: " + normalizado
        );

        if ("ENTREGADO".equals(normalizado)) {
            notificacionService.crearNotificacion(
                    parada.getPedido().getComprador().getIdUsuario(),
                    "Tu pedido llego a destino",
                    "El repartidor marco tu lote \"" + parada.getPedido().getLote().getTitulo() + "\" como ENTREGADO. Confirma la recepcion para liberar el pago Escrow.",
                    "ENVIO",
                    parada.getPedido().getId()
            );
        }

        return convertirParadaADto(guardada);
    }

    @Override
    @Transactional
    public RutaOptimizadaDto optimizarRuta(Long idRuta) {
        RutaDespachoEntity ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada con ID: " + idRuta));

        List<ParadaEntregaEntity> activas = paradaRepository.findByRuta_IdOrderBySecuenciaParadaAsc(idRuta).stream()
                .filter(p -> !"REPROGRAMADO".equalsIgnoreCase(p.getEstado()) && !"FALLIDO".equalsIgnoreCase(p.getEstado()))
                .collect(Collectors.toList());

        return ejecutarOptimizacionVial(ruta, activas, "Vecino mas cercano + Enrutamiento Vial Real");
    }

    @Override
    @Transactional
    public RutaOptimizadaDto recalcularRutaOmitiendoParada(Long idRuta, Long idParadaOmitida) {
        RutaDespachoEntity ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new ResourceNotFoundException("Ruta no encontrada con ID: " + idRuta));

        ParadaEntregaEntity omitida = paradaRepository.findById(idParadaOmitida)
                .orElseThrow(() -> new ResourceNotFoundException("Parada no encontrada con ID: " + idParadaOmitida));

        if ("ENTREGADO".equalsIgnoreCase(omitida.getEstado())) {
            throw new BadRequestException("No se puede omitir una parada que ya fue entregada");
        }
        if ("REPROGRAMADO".equalsIgnoreCase(omitida.getEstado())) {
            throw new BadRequestException("Esta parada ya fue marcada como REPROGRAMADO");
        }

        omitida.setEstado("REPROGRAMADO");
        paradaRepository.save(omitida);

        List<ParadaEntregaEntity> restantes = paradaRepository.findByRuta_IdOrderBySecuenciaParadaAsc(idRuta).stream()
                .filter(p -> !p.getId().equals(idParadaOmitida)
                        && !"REPROGRAMADO".equalsIgnoreCase(p.getEstado())
                        && !"FALLIDO".equalsIgnoreCase(p.getEstado()))
                .collect(Collectors.toList());

        auditoriaService.registrarEvento(
                ruta.getConductor().getId(),
                "tm_rutas_despacho",
                String.valueOf(idRuta),
                "UPDATE",
                "Parada omitida: #" + idParadaOmitida,
                "Ruta recalculada omitiendo parada reprogramada (" + restantes.size() + " paradas activas)"
        );

        return ejecutarOptimizacionVial(ruta, restantes, "Recalculo vial dinamico sin parada #" + idParadaOmitida);
    }

    @Override
    @Transactional(readOnly = true)
    public SeguimientoEnvioDto obtenerSeguimientoPorPedido(String idPedido) {
        PedidoEntity pedido = pedidoRepository.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + idPedido));

        var paradas = paradaRepository.findByPedido_Id(idPedido);
        ParadaEntregaEntity parada = paradas.isEmpty() ? null : paradas.get(paradas.size() - 1);

        String origenDir = pedido.getLote().getFabricante().getDireccionTaller() + ", " + pedido.getLote().getFabricante().getDistrito();
        GeocodificacionExternaDto geoOrigen = externalApiService.geocodificarDireccionLima(origenDir);
        GeocodificacionExternaDto geoDestino = externalApiService.geocodificarDireccionLima(pedido.getDireccionEnvio());
        ClimaLimaExternoDto clima = externalApiService.obtenerClimaLima(pedido.getDireccionEnvio(), geoDestino.getLatitud(), geoDestino.getLongitud());

        RutaVialExternaDto rutaVial = externalApiService.calcularRutaVial(List.of(
                new double[]{geoOrigen.getLatitud(), geoOrigen.getLongitud()},
                new double[]{geoDestino.getLatitud(), geoDestino.getLongitud()}
        ));

        double distTotal = rutaVial.getDistanciaKm();
        int duracionTotalMin = rutaVial.getDuracionMinutos();
        List<double[]> geom = rutaVial.getGeometriaLatLon();

        double progreso = switch (pedido.getEstado().toUpperCase()) {
            case "ENTREGADO" -> 1.0;
            case "EN_CAMINO" -> (parada != null && "ENTREGADO".equalsIgnoreCase(parada.getEstado())) ? 0.96 : 0.72;
            default -> 0.05;
        };

        // Posicionar vehiculo exactamente sobre la geometria vial real
        double vehLat;
        double vehLon;
        if (geom != null && !geom.isEmpty()) {
            int idx = Math.min(geom.size() - 1, Math.max(0, (int) Math.round((geom.size() - 1) * progreso)));
            vehLat = geom.get(idx)[0];
            vehLon = geom.get(idx)[1];
        } else {
            vehLat = geoOrigen.getLatitud() + (geoDestino.getLatitud() - geoOrigen.getLatitud()) * progreso;
            vehLon = geoOrigen.getLongitud() + (geoDestino.getLongitud() - geoOrigen.getLongitud()) * progreso;
        }

        double distRestante = Math.max(0.0, Math.round(distTotal * (1.0 - progreso) * 100.0) / 100.0);
        int etaMin = Math.max(0, (int) Math.ceil(duracionTotalMin * (1.0 - progreso)));
        boolean alerta500m = distRestante <= 0.5 && !"ENTREGADO".equalsIgnoreCase(pedido.getEstado());

        String mensaje = switch (pedido.getEstado().toUpperCase()) {
            case "ENTREGADO" -> "Pedido entregado en destino y validado por el comprador.";
            case "EN_CAMINO" -> alerta500m
                    ? "Repartidor a menos de 500 metros de tu direccion de entrega."
                    : "Unidad en ruta hacia tu direccion en Lima. Tiempo estimado: " + etaMin + " min.";
            case "EN_CUSTODIA" -> "Pago protegido en custodia. En espera de asignacion a unidad de despacho.";
            case "DISPUTADO" -> "Envio en revision por disputa abierta. Fondos congelados.";
            default -> "Estado actual del pedido: " + pedido.getEstado();
        };

        return SeguimientoEnvioDto.builder()
                .idPedido(pedido.getId())
                .estadoPedido(pedido.getEstado())
                .estadoParada(parada != null ? parada.getEstado() : "SIN_ASIGNAR")
                .idRuta(parada != null ? parada.getRuta().getId() : null)
                .correoConductor(parada != null ? parada.getRuta().getConductor().getCorreo() : "Por asignar")
                .secuenciaParada(parada != null ? parada.getSecuenciaParada() : null)
                .origenTaller(pedido.getLote().getFabricante().getRazonSocial() + " (" + pedido.getLote().getFabricante().getDistrito() + ")")
                .origenLat(geoOrigen.getLatitud())
                .origenLon(geoOrigen.getLongitud())
                .destinoEntrega(pedido.getDireccionEnvio())
                .destinoLat(geoDestino.getLatitud())
                .destinoLon(geoDestino.getLongitud())
                .vehiculoLat(vehLat)
                .vehiculoLon(vehLon)
                .distanciaRestanteKm(distRestante)
                .etaMinutos(etaMin)
                .alertaProximidad500m(alerta500m)
                .mensajeSeguimiento(mensaje)
                .proveedorRuta(rutaVial.getProveedor())
                .geometriaRuta(geom)
                .climaDestino(clima)
                .build();
    }

    private RutaOptimizadaDto ejecutarOptimizacionVial(RutaDespachoEntity ruta, List<ParadaEntregaEntity> pendientes, String algoritmo) {
        // Geocodificar el punto de partida (Hub Gamarra) dinamicamente mediante API externa real
        GeocodificacionExternaDto geoHub = externalApiService.geocodificarDireccionLima(hubAddress);
        double hubLat = geoHub.getLatitud();
        double hubLon = geoHub.getLongitud();

        Map<Long, GeocodificacionExternaDto> geoMap = new HashMap<>();
        for (ParadaEntregaEntity p : pendientes) {
            geoMap.put(p.getId(), externalApiService.geocodificarDireccionLima(p.getPedido().getDireccionEnvio()));
        }

        List<ParadaEntregaEntity> remaining = new ArrayList<>(pendientes);
        List<RutaOptimizadaDto.ParadaGeolocalizada> ordered = new ArrayList<>();
        List<double[]> waypoints = new ArrayList<>();
        waypoints.add(new double[]{hubLat, hubLon});

        double curLat = hubLat;
        double curLon = hubLon;
        double totalKm = 0.0;
        int totalMin = 0;
        int seq = 1;

        while (!remaining.isEmpty()) {
            ParadaEntregaEntity best = null;
            double bestDist = Double.MAX_VALUE;
            for (ParadaEntregaEntity candidate : remaining) {
                GeocodificacionExternaDto g = geoMap.get(candidate.getId());
                double d = externalApiService.calcularDistanciaKm(curLat, curLon, g.getLatitud(), g.getLongitud());
                if (d < bestDist) {
                    bestDist = d;
                    best = candidate;
                }
            }
            remaining.remove(best);
            best.setSecuenciaParada(seq);
            paradaRepository.save(best);

            GeocodificacionExternaDto g = geoMap.get(best.getId());
            RutaVialExternaDto tramoVial = externalApiService.calcularRutaVial(List.of(
                    new double[]{curLat, curLon},
                    new double[]{g.getLatitud(), g.getLongitud()}
            ));

            totalKm = Math.round((totalKm + tramoVial.getDistanciaKm()) * 100.0) / 100.0;
            totalMin += tramoVial.getDuracionMinutos();

            ordered.add(RutaOptimizadaDto.ParadaGeolocalizada.builder()
                    .idParada(best.getId())
                    .idPedido(best.getPedido().getId())
                    .secuencia(seq++)
                    .estado(best.getEstado())
                    .nombreComprador(best.getPedido().getComprador().getNombreCompleto())
                    .direccionEnvio(best.getPedido().getDireccionEnvio())
                    .latitud(g.getLatitud())
                    .longitud(g.getLongitud())
                    .distanciaDesdeAnteriorKm(tramoVial.getDistanciaKm())
                    .etaMinutosAcumulado(totalMin)
                    .build());

            waypoints.add(new double[]{g.getLatitud(), g.getLongitud()});
            curLat = g.getLatitud();
            curLon = g.getLongitud();
        }

        List<double[]> geometriaCompleta = List.of();
        String proveedorRuta = geoHub.getProveedor();
        if (waypoints.size() >= 2) {
            RutaVialExternaDto rutaCompleta = externalApiService.calcularRutaVial(waypoints);
            geometriaCompleta = rutaCompleta.getGeometriaLatLon();
            totalKm = rutaCompleta.getDistanciaKm();
            totalMin = rutaCompleta.getDuracionMinutos();
            proveedorRuta = rutaCompleta.getProveedor();
        }

        ClimaLimaExternoDto clima = externalApiService.obtenerClimaLima("La Victoria (Hub Gamarra)", hubLat, hubLon);

        return RutaOptimizadaDto.builder()
                .idRuta(ruta.getId())
                .origenNombre("Hub Textil Gamarra - La Victoria, Lima")
                .origenLat(hubLat)
                .origenLon(hubLon)
                .distanciaTotalKm(totalKm)
                .tiempoEstimadoMinutos(totalMin)
                .algoritmoAplicado(algoritmo)
                .proveedorRuta(proveedorRuta)
                .geometriaRuta(geometriaCompleta)
                .climaLima(clima)
                .paradasOrdenadas(ordered)
                .build();
    }

    private RutaDespachoDto convertirADto(RutaDespachoEntity entity) {
        List<ParadaEntregaDto> paradas = paradaRepository.findByRuta_IdOrderBySecuenciaParadaAsc(entity.getId()).stream()
                .map(this::convertirParadaADto)
                .collect(Collectors.toList());

        return RutaDespachoDto.builder()
                .id(entity.getId())
                .idConductor(entity.getConductor().getId())
                .correoConductor(entity.getConductor().getCorreo())
                .fechaAsignada(entity.getFechaAsignada())
                .estado(entity.getEstado())
                .paradas(paradas)
                .build();
    }

    private ParadaEntregaDto convertirParadaADto(ParadaEntregaEntity entity) {
        return ParadaEntregaDto.builder()
                .id(entity.getId())
                .idRuta(entity.getRuta().getId())
                .idPedido(entity.getPedido().getId())
                .secuenciaParada(entity.getSecuenciaParada())
                .estado(entity.getEstado())
                .direccionEnvio(entity.getPedido().getDireccionEnvio())
                .nombreComprador(entity.getPedido().getComprador().getNombreCompleto())
                .build();
    }
}
