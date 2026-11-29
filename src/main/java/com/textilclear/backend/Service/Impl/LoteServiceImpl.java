package com.textilclear.backend.Service.Impl;

import com.textilclear.backend.Dto.*;
import com.textilclear.backend.Entity.*;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Exceptions.ResourceNotFoundException;
import com.textilclear.backend.Repository.*;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.ExternalApiService;
import com.textilclear.backend.Service.LoteService;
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
public class LoteServiceImpl implements LoteService {

    private final LoteRepository loteRepository;
    private final FabricanteRepository fabricanteRepository;
    private final ImagenLoteRepository imagenLoteRepository;
    private final OfertaRelampagoRepository ofertaRelampagoRepository;
    private final ResenaRepository resenaRepository;
    private final AuditoriaService auditoriaService;
    private final ExternalApiService externalApiService;

    @Override
    @Transactional
    public LoteResponseDto publicarLote(LoteRequestDto dto) {
        FabricanteEntity fabricante = fabricanteRepository.findById(dto.getIdFabricante())
                .orElseThrow(() -> new ResourceNotFoundException("Fabricante no encontrado con ID: " + dto.getIdFabricante()));

        String loteId = UUID.randomUUID().toString();
        BigDecimal precioTotal = dto.getPrecioUnitario().multiply(BigDecimal.valueOf(dto.getCantidad()))
                .setScale(2, RoundingMode.HALF_UP);

        LoteEntity lote = LoteEntity.builder()
                .id(loteId)
                .fabricante(fabricante)
                .titulo(dto.getTitulo().trim())
                .tipoProducto(dto.getTipoProducto().toUpperCase().trim())
                .material(dto.getMaterial().trim())
                .cantidad(dto.getCantidad())
                .precioUnitario(dto.getPrecioUnitario())
                .precioTotal(precioTotal)
                .precioSugeridoIa(dto.getPrecioSugeridoIa())
                .estado("DISPONIBLE")
                .fechaCreacion(LocalDateTime.now())
                .build();

        LoteEntity guardado = loteRepository.save(lote);

        if (dto.getImagenesUrls() != null && !dto.getImagenesUrls().isEmpty()) {
            int orden = 1;
            for (String url : dto.getImagenesUrls()) {
                if (url == null || url.isBlank()) continue;
                if (orden > 5) break;
                ImagenLoteEntity img = ImagenLoteEntity.builder()
                        .lote(guardado)
                        .urlImagen(url.trim())
                        .orden(orden++)
                        .estado("ACTIVO")
                        .build();
                imagenLoteRepository.save(img);
            }
        }

        auditoriaService.registrarEvento(
                fabricante.getIdUsuario(),
                "tm_lotes",
                guardado.getId(),
                "INSERT",
                null,
                "Publicacion de lote: " + guardado.getTitulo() + " (Cantidad: " + guardado.getCantidad() + ", S/ " + guardado.getPrecioUnitario() + ")"
        );

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public LoteResponseDto actualizarLote(String id, LoteRequestDto dto) {
        LoteEntity lote = loteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con ID: " + id));

        if ("VENDIDO".equalsIgnoreCase(lote.getEstado())) {
            throw new BadRequestException("No se puede editar un lote que ya fue vendido");
        }

        String anterior = lote.getTitulo() + " | Cant: " + lote.getCantidad() + " | P.U.: S/ " + lote.getPrecioUnitario();
        lote.setTitulo(dto.getTitulo().trim());
        lote.setTipoProducto(dto.getTipoProducto().toUpperCase().trim());
        lote.setMaterial(dto.getMaterial().trim());
        lote.setCantidad(dto.getCantidad());
        lote.setPrecioUnitario(dto.getPrecioUnitario());
        lote.setPrecioTotal(dto.getPrecioUnitario().multiply(BigDecimal.valueOf(dto.getCantidad())).setScale(2, RoundingMode.HALF_UP));
        if (dto.getPrecioSugeridoIa() != null) {
            lote.setPrecioSugeridoIa(dto.getPrecioSugeridoIa());
        }

        LoteEntity guardado = loteRepository.save(lote);

        auditoriaService.registrarEvento(
                lote.getFabricante().getIdUsuario(),
                "tm_lotes",
                guardado.getId(),
                "UPDATE",
                anterior,
                guardado.getTitulo() + " | Cant: " + guardado.getCantidad() + " | P.U.: S/ " + guardado.getPrecioUnitario()
        );

        return convertirADto(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoteResponseDto> listarTodos() {
        return loteRepository.findAllByOrderByFechaCreacionDesc().stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoteResponseDto> listarDisponibles() {
        return loteRepository.findByEstadoOrderByFechaCreacionDesc("DISPONIBLE").stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoteResponseDto> listarPorFabricante(String idFabricante) {
        return loteRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante).stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public LoteResponseDto obtenerPorId(String id) {
        LoteEntity lote = loteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con ID: " + id));
        return convertirADto(lote);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoteResponseDto> filtrarLotes(String search, String tipoProducto, String material, String distrito,
                                              Integer minCantidad, BigDecimal minPrecio, BigDecimal maxPrecio,
                                              String estado, Boolean soloOfertas) {
        String s = safeStr(search);
        String tp = safeStr(tipoProducto);
        String mat = safeStr(material);
        String dist = safeStr(distrito);
        String est = safeStr(estado);

        List<LoteResponseDto> resultados = loteRepository
                .filtrarLotesAvanzado(s, tp, mat, dist, minCantidad, minPrecio, maxPrecio, est)
                .stream()
                .map(this::convertirADto)
                .collect(Collectors.toList());

        if (Boolean.TRUE.equals(soloOfertas)) {
            resultados = resultados.stream()
                    .filter(l -> l.getOfertaActiva() != null && !l.getOfertaActiva().isEstaExpirada())
                    .collect(Collectors.toList());
        }
        return resultados;
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<LoteResponseDto> filtrarLotesPaginado(
            String search, String tipoProducto, String material, String distrito,
            Integer minCantidad, BigDecimal minPrecio, BigDecimal maxPrecio,
            String estado, Boolean soloOfertas, int page, int size) {
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));

        org.springframework.data.domain.Page<LoteEntity> result = loteRepository.filtrarLotesAvanzadoPaginado(
                safeStr(search), safeStr(tipoProducto), safeStr(material), safeStr(distrito),
                minCantidad, minPrecio, maxPrecio, safeStr(estado),
                Boolean.TRUE.equals(soloOfertas), LocalDateTime.now(), pageable);

        return com.textilclear.backend.Dto.PageResponseDto.from(result, this::convertirADto);
    }

    @Override
    public PrecioIaResponseDto calcularPrecioSugeridoIa(PrecioIaRequestDto dto) {
        BigDecimal precioBase = dto.getPrecioBase();
        String mat = dto.getMaterial().toLowerCase();
        int cant = dto.getCantidad();

        double factorDescuento = 0.20;
        if (mat.contains("pima") || mat.contains("oxford")) {
            factorDescuento = 0.15;
        } else if (mat.contains("poliester") || mat.contains("poliester") || mat.contains("sintetico") || mat.contains("polar") || mat.contains("taslan")) {
            factorDescuento = 0.30;
        } else if (mat.contains("denim") || mat.contains("drill") || mat.contains("french terry")) {
            factorDescuento = 0.22;
        }

        if (cant >= 500) {
            factorDescuento += 0.10;
        } else if (cant >= 100) {
            factorDescuento += 0.05;
        }

        if (factorDescuento > 0.50) {
            factorDescuento = 0.50;
        }

        BigDecimal sugerido = precioBase.multiply(BigDecimal.valueOf(1.0 - factorDescuento))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal rangoMin = sugerido.multiply(BigDecimal.valueOf(0.90)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal rangoMax = sugerido.multiply(BigDecimal.valueOf(1.10)).setScale(2, RoundingMode.HALF_UP);
        int pct = (int) Math.round(factorDescuento * 100);

        TipoCambioExternoDto fx = externalApiService.obtenerTipoCambioPen();
        BigDecimal sugeridoUsd = sugerido.multiply(fx.getTasaUsd()).setScale(2, RoundingMode.HALF_UP);

        String explicacion = String.format(
                "Modelo predictivo TextilClear: Para '%s' (%d u., %s), se recomienda un descuento de %d%% sobre el costo base (S/ %s -> S/ %s / US$ %s al tipo de cambio %s) para liquidacion en 72h en Lima Metropolitana.",
                dto.getMaterial(), cant, dto.getTipoProducto(), pct, precioBase, sugerido, sugeridoUsd, fx.getEstadoConexion()
        );

        return PrecioIaResponseDto.builder()
                .precioSugeridoUnitario(sugerido)
                .rangoMinimo(rangoMin)
                .rangoMaximo(rangoMax)
                .porcentajeDescuentoSugerido(pct)
                .precioSugeridoUsd(sugeridoUsd)
                .tipoCambioPenUsd(fx.getTasaUsd())
                .fuenteTipoCambio(fx.getProveedor() + " [" + fx.getEstadoConexion() + "]")
                .mercadoReferencial("Confeccionistas y PYMEs textiles de Lima Metropolitana (Gamarra)")
                .explicacion(explicacion)
                .build();
    }

    @Override
    @Transactional
    public LoteResponseDto cambiarEstado(String id, String nuevoEstado) {
        LoteEntity lote = loteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lote no encontrado con ID: " + id));

        String normalizado = nuevoEstado.toUpperCase().trim();
        if (!normalizado.equals("DISPONIBLE") && !normalizado.equals("RESERVADO")
                && !normalizado.equals("VENDIDO") && !normalizado.equals("PAUSADO")) {
            throw new BadRequestException("Estado de lote invalido: " + nuevoEstado);
        }

        String ant = lote.getEstado();
        lote.setEstado(normalizado);
        LoteEntity guardado = loteRepository.save(lote);

        auditoriaService.registrarEvento(
                lote.getFabricante().getIdUsuario(),
                "tm_lotes",
                id,
                "UPDATE",
                "Estado anterior: " + ant,
                "Estado actualizado: " + normalizado
        );

        return convertirADto(guardado);
    }

    private LoteResponseDto convertirADto(LoteEntity entity) {
        List<String> imgs = imagenLoteRepository.findByLote_IdOrderByOrdenAsc(entity.getId()).stream()
                .filter(i -> !"ELIMINADO".equalsIgnoreCase(i.getEstado()))
                .map(ImagenLoteEntity::getUrlImagen)
                .collect(Collectors.toList());

        OfertaRelampagoResponseDto ofertaDto = null;
        var ofertaOpt = ofertaRelampagoRepository.findFirstByLote_IdAndEstadoOrderByIdDesc(entity.getId(), "ACTIVA");
        if (ofertaOpt.isPresent()) {
            OfertaRelampagoEntity o = ofertaOpt.get();
            BigDecimal precioConDesc = entity.getPrecioUnitario()
                    .multiply(BigDecimal.ONE.subtract(o.getPorcentajeDescuento().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)))
                    .setScale(2, RoundingMode.HALF_UP);

            boolean expirada = o.getFechaExpiracion().isBefore(LocalDateTime.now());
            ofertaDto = OfertaRelampagoResponseDto.builder()
                    .id(o.getId())
                    .idLote(entity.getId())
                    .tituloLote(entity.getTitulo())
                    .precioOriginal(entity.getPrecioUnitario())
                    .porcentajeDescuento(o.getPorcentajeDescuento())
                    .precioConDescuento(precioConDesc)
                    .fechaExpiracion(o.getFechaExpiracion())
                    .estado(o.getEstado())
                    .estaExpirada(expirada)
                    .build();
        }

        List<ResenaEntity> resenasFab = resenaRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(entity.getFabricante().getIdUsuario());
        double promedioFab = resenasFab.isEmpty() ? 0.0 :
                Math.round(resenasFab.stream().mapToInt(ResenaEntity::getCalificacion).average().orElse(0.0) * 10.0) / 10.0;

        BigDecimal tasaUsd = externalApiService.obtenerTipoCambioPen().getTasaUsd();
        BigDecimal precioUsd = entity.getPrecioUnitario().multiply(tasaUsd).setScale(2, RoundingMode.HALF_UP);

        return LoteResponseDto.builder()
                .id(entity.getId())
                .idFabricante(entity.getFabricante().getIdUsuario())
                .razonSocialFabricante(entity.getFabricante().getRazonSocial())
                .distritoFabricante(entity.getFabricante().getDistrito())
                .fabricanteVerificado("VERIFICADO".equalsIgnoreCase(entity.getFabricante().getEstadoVerificacion()))
                .calificacionPromedio(promedioFab)
                .totalResenas((long) resenasFab.size())
                .titulo(entity.getTitulo())
                .tipoProducto(entity.getTipoProducto())
                .material(entity.getMaterial())
                .cantidad(entity.getCantidad())
                .precioUnitario(entity.getPrecioUnitario())
                .precioTotal(entity.getPrecioTotal())
                .precioSugeridoIa(entity.getPrecioSugeridoIa())
                .precioUnitarioUsd(precioUsd)
                .estado(entity.getEstado())
                .fechaCreacion(entity.getFechaCreacion())
                .imagenes(imgs)
                .ofertaActiva(ofertaDto)
                .build();
    }

    private String safeStr(String val) {
        return (val == null) ? "" : val.trim();
    }
}
