package com.textilclear.backend.Service.Impl;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.textilclear.backend.Dto.ReporteDashboardDto;
import com.textilclear.backend.Dto.ReporteVentaItemDto;
import com.textilclear.backend.Entity.*;
import com.textilclear.backend.Exceptions.BadRequestException;
import com.textilclear.backend.Repository.*;
import com.textilclear.backend.Service.AuditoriaService;
import com.textilclear.backend.Service.ExternalApiService;
import com.textilclear.backend.Service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final LoteRepository loteRepository;
    private final PedidoRepository pedidoRepository;
    private final TransaccionCustodiaRepository custodiaRepository;
    private final OfertaRelampagoRepository ofertaRepository;
    private final FabricanteRepository fabricanteRepository;
    private final ResenaRepository resenaRepository;
    private final ExternalApiService externalApiService;
    private final AuditoriaService auditoriaService;

    @Override
    @Transactional(readOnly = true)
    public ReporteDashboardDto obtenerDashboard(String idFabricante) {
        List<LoteEntity> lotes = (idFabricante != null && !idFabricante.isBlank())
                ? loteRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante)
                : loteRepository.findAllByOrderByFechaCreacionDesc();

        List<PedidoEntity> pedidos = (idFabricante != null && !idFabricante.isBlank())
                ? pedidoRepository.findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante)
                : pedidoRepository.findAllByOrderByFechaCreacionDesc();

        List<ResenaEntity> resenas = (idFabricante != null && !idFabricante.isBlank())
                ? resenaRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(idFabricante)
                : resenaRepository.findAllByOrderByFechaCreacionDesc();

        long disponibles = lotes.stream().filter(l -> "DISPONIBLE".equalsIgnoreCase(l.getEstado())).count();
        long reservados = lotes.stream().filter(l -> "RESERVADO".equalsIgnoreCase(l.getEstado())).count();
        long vendidos = lotes.stream().filter(l -> "VENDIDO".equalsIgnoreCase(l.getEstado())).count();

        long entregados = pedidos.stream().filter(p -> "ENTREGADO".equalsIgnoreCase(p.getEstado())).count();
        long enCustodia = pedidos.stream().filter(p -> "EN_CUSTODIA".equalsIgnoreCase(p.getEstado())).count();
        long enCamino = pedidos.stream().filter(p -> "EN_CAMINO".equalsIgnoreCase(p.getEstado())).count();
        long disputados = pedidos.stream().filter(p -> "DISPUTADO".equalsIgnoreCase(p.getEstado())).count();

        long ofertasActivas = ofertaRepository
                .findByEstadoAndFechaExpiracionAfterOrderByFechaExpiracionAsc("ACTIVA", LocalDateTime.now())
                .stream()
                .filter(o -> idFabricante == null || idFabricante.isBlank()
                        || o.getLote().getFabricante().getIdUsuario().equals(idFabricante))
                .count();

        BigDecimal ingresosLiberados = pedidos.stream()
                .filter(p -> "ENTREGADO".equalsIgnoreCase(p.getEstado()))
                .map(PedidoEntity::getMontoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal fondosEnCustodia = pedidos.stream()
                .filter(p -> "EN_CUSTODIA".equalsIgnoreCase(p.getEstado())
                        || "EN_CAMINO".equalsIgnoreCase(p.getEstado())
                        || "DISPUTADO".equalsIgnoreCase(p.getEstado()))
                .map(PedidoEntity::getMontoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal valorInventarioActivo = lotes.stream()
                .filter(l -> "DISPONIBLE".equalsIgnoreCase(l.getEstado()))
                .map(LoteEntity::getPrecioTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long unidadesLiquidadas = lotes.stream()
                .filter(l -> "VENDIDO".equalsIgnoreCase(l.getEstado()))
                .mapToLong(LoteEntity::getCantidad)
                .sum();

        double promedioGlobal = resenas.isEmpty() ? 0.0 :
                Math.round(resenas.stream().mapToInt(ResenaEntity::getCalificacion).average().orElse(0.0) * 100.0) / 100.0;

        Map<String, Long> lotesPorMaterial = lotes.stream()
                .collect(Collectors.groupingBy(LoteEntity::getMaterial, LinkedHashMap::new, Collectors.counting()));

        Map<String, BigDecimal> ingresosPorDistrito = new LinkedHashMap<>();
        for (PedidoEntity p : pedidos) {
            if (!"CANCELADO".equalsIgnoreCase(p.getEstado())) {
                String dist = p.getLote().getFabricante().getDistrito();
                ingresosPorDistrito.merge(dist, p.getMontoTotal(), BigDecimal::add);
            }
        }

        Map<String, Long> pedidosPorEstado = pedidos.stream()
                .collect(Collectors.groupingBy(PedidoEntity::getEstado, LinkedHashMap::new, Collectors.counting()));

        List<ReporteDashboardDto.RankingFabricanteItem> ranking = fabricanteRepository.findAll().stream()
                .map(fab -> {
                    List<LoteEntity> fabLotes = loteRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(fab.getIdUsuario());
                    List<PedidoEntity> fabPedidos = pedidoRepository.findByLote_Fabricante_IdUsuarioOrderByFechaCreacionDesc(fab.getIdUsuario());
                    List<ResenaEntity> fabResenas = resenaRepository.findByFabricante_IdUsuarioOrderByFechaCreacionDesc(fab.getIdUsuario());
                    long soldCount = fabLotes.stream().filter(l -> "VENDIDO".equalsIgnoreCase(l.getEstado())).count();
                    BigDecimal rev = fabPedidos.stream()
                            .filter(p -> "ENTREGADO".equalsIgnoreCase(p.getEstado()))
                            .map(PedidoEntity::getMontoTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    double avg = fabResenas.isEmpty() ? 0.0 :
                            Math.round(fabResenas.stream().mapToInt(ResenaEntity::getCalificacion).average().orElse(0.0) * 100.0) / 100.0;

                    return ReporteDashboardDto.RankingFabricanteItem.builder()
                            .idFabricante(fab.getIdUsuario())
                            .razonSocial(fab.getRazonSocial())
                            .distrito(fab.getDistrito())
                            .estadoVerificacion(fab.getEstadoVerificacion())
                            .lotesVendidos(soldCount)
                            .ingresosLiberados(rev)
                            .calificacionPromedio(avg)
                            .totalResenas((long) fabResenas.size())
                            .build();
                })
                .sorted(Comparator.comparing(ReporteDashboardDto.RankingFabricanteItem::getIngresosLiberados).reversed())
                .collect(Collectors.toList());

        BigDecimal tipoCambioUsd = externalApiService.obtenerTipoCambioPen().getTasaUsd();

        return ReporteDashboardDto.builder()
                .totalLotes((long) lotes.size())
                .lotesDisponibles(disponibles)
                .lotesReservados(reservados)
                .lotesVendidos(vendidos)
                .totalPedidos((long) pedidos.size())
                .pedidosEntregados(entregados)
                .pedidosEnCustodia(enCustodia)
                .pedidosEnCamino(enCamino)
                .pedidosDisputados(disputados)
                .ofertasRelampagoActivas(ofertasActivas)
                .ingresosLiberados(ingresosLiberados)
                .fondosEnCustodia(fondosEnCustodia)
                .valorInventarioActivo(valorInventarioActivo)
                .unidadesLiquidadas(unidadesLiquidadas)
                .calificacionPromedioGlobal(promedioGlobal)
                .tipoCambioPenUsd(tipoCambioUsd)
                .lotesPorMaterial(lotesPorMaterial)
                .ingresosPorDistrito(ingresosPorDistrito)
                .pedidosPorEstado(pedidosPorEstado)
                .rankingFabricantes(ranking)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporteVentaItemDto> obtenerVentasPorRango(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante) {
        LocalDateTime inicio = (fechaInicio != null ? fechaInicio : LocalDate.now().minusMonths(3)).atStartOfDay();
        LocalDateTime fin = (fechaFin != null ? fechaFin : LocalDate.now()).atTime(LocalTime.MAX);

        List<PedidoEntity> pedidos = (idFabricante != null && !idFabricante.isBlank())
                ? pedidoRepository.findByLote_Fabricante_IdUsuarioAndFechaCreacionBetweenOrderByFechaCreacionDesc(idFabricante, inicio, fin)
                : pedidoRepository.findByFechaCreacionBetweenOrderByFechaCreacionDesc(inicio, fin);

        return pedidos.stream().map(p -> {
            TransaccionCustodiaEntity cust = custodiaRepository.findByPedido_Id(p.getId()).orElse(null);
            return ReporteVentaItemDto.builder()
                    .idPedido(p.getId())
                    .fecha(p.getFechaCreacion())
                    .tituloLote(p.getLote().getTitulo())
                    .material(p.getLote().getMaterial())
                    .cantidad(p.getLote().getCantidad())
                    .fabricante(p.getLote().getFabricante().getRazonSocial())
                    .comprador(p.getComprador().getNombreCompleto())
                    .estadoPedido(p.getEstado())
                    .estadoCustodia(cust != null ? cust.getEstado() : "N/A")
                    .montoTotal(p.getMontoTotal())
                    .referenciaPasarela(cust != null ? cust.getReferenciaPasarela() : "-")
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public com.textilclear.backend.Dto.PageResponseDto<ReporteVentaItemDto> obtenerVentasPorRangoPaginado(
            LocalDate fechaInicio, LocalDate fechaFin, String idFabricante, int page, int size) {
        LocalDateTime inicio = (fechaInicio != null ? fechaInicio : LocalDate.now().minusMonths(3)).atStartOfDay();
        LocalDateTime fin = (fechaFin != null ? fechaFin : LocalDate.now()).atTime(LocalTime.MAX);
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(
                com.textilclear.backend.Dto.PageResponseDto.safePage(page),
                com.textilclear.backend.Dto.PageResponseDto.safeSize(size));

        org.springframework.data.domain.Page<PedidoEntity> pedidosPage = (idFabricante != null && !idFabricante.isBlank())
                ? pedidoRepository.findByLote_Fabricante_IdUsuarioAndFechaCreacionBetweenOrderByFechaCreacionDesc(idFabricante, inicio, fin, pageable)
                : pedidoRepository.findByFechaCreacionBetweenOrderByFechaCreacionDesc(inicio, fin, pageable);

        return com.textilclear.backend.Dto.PageResponseDto.from(pedidosPage, p -> {
            TransaccionCustodiaEntity cust = custodiaRepository.findByPedido_Id(p.getId()).orElse(null);
            return ReporteVentaItemDto.builder()
                    .idPedido(p.getId())
                    .fecha(p.getFechaCreacion())
                    .tituloLote(p.getLote().getTitulo())
                    .material(p.getLote().getMaterial())
                    .cantidad(p.getLote().getCantidad())
                    .fabricante(p.getLote().getFabricante().getRazonSocial())
                    .comprador(p.getComprador().getNombreCompleto())
                    .estadoPedido(p.getEstado())
                    .estadoCustodia(cust != null ? cust.getEstado() : "N/A")
                    .montoTotal(p.getMontoTotal())
                    .referenciaPasarela(cust != null ? cust.getReferenciaPasarela() : "-")
                    .build();
        });
    }

    @Override
    @Transactional
    public byte[] exportarVentasCsv(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante) {
        List<ReporteVentaItemDto> items = obtenerVentasPorRango(fechaInicio, fechaFin, idFabricante);
        if (items.isEmpty()) {
            throw new BadRequestException("No existen transacciones en el periodo seleccionado");
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM para Excel en español
        sb.append("ID Pedido,Fecha,Lote Textil,Material,Cantidad,Fabricante,Comprador,Estado Pedido,Estado Custodia,Referencia Escrow,Monto Total (S/)\n");
        for (ReporteVentaItemDto i : items) {
            sb.append(csv(i.getIdPedido())).append(',')
              .append(csv(i.getFecha() != null ? i.getFecha().format(fmt) : "")).append(',')
              .append(csv(i.getTituloLote())).append(',')
              .append(csv(i.getMaterial())).append(',')
              .append(i.getCantidad()).append(',')
              .append(csv(i.getFabricante())).append(',')
              .append(csv(i.getComprador())).append(',')
              .append(csv(i.getEstadoPedido())).append(',')
              .append(csv(i.getEstadoCustodia())).append(',')
              .append(csv(i.getReferenciaPasarela())).append(',')
              .append(i.getMontoTotal()).append('\n');
        }

        auditoriaService.registrarEvento(
                idFabricante,
                "tm_pedidos",
                "EXPORT-CSV",
                "EXPORT",
                null,
                "Exportacion de reporte CSV (" + items.size() + " transacciones)"
        );
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    @Transactional
    public byte[] exportarVentasPdf(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante) {
        List<ReporteVentaItemDto> items = obtenerVentasPorRango(fechaInicio, fechaFin, idFabricante);
        if (items.isEmpty()) {
            throw new BadRequestException("No existen transacciones en el periodo seleccionado");
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Color indigo = new Color(41, 54, 111);
            Color orange = new Color(233, 104, 64);
            Color lightGray = new Color(244, 245, 248);

            Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, indigo);
            Font subtitleFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
            Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            Font cellFont = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.BLACK);
            Font boldFont = new Font(Font.HELVETICA, 10, Font.BOLD, orange);

            Paragraph title = new Paragraph("TextilClear - Reporte Ejecutivo de Ventas e Inventario Liquidado", titleFont);
            title.setSpacingAfter(4);
            doc.add(title);

            String rangoStr = String.format("Periodo: %s al %s  |  Generado: %s  |  Total operaciones: %d",
                    fechaInicio != null ? fechaInicio : LocalDate.now().minusMonths(3),
                    fechaFin != null ? fechaFin : LocalDate.now(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    items.size());
            Paragraph sub = new Paragraph(rangoStr, subtitleFont);
            sub.setSpacingAfter(14);
            doc.add(sub);

            BigDecimal totalMonto = items.stream()
                    .map(ReporteVentaItemDto::getMontoTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            int totalUnidades = items.stream().mapToInt(ReporteVentaItemDto::getCantidad).sum();

            Paragraph kpi = new Paragraph(
                    String.format("Monto Total Facturado: S/ %,.2f   |   Unidades Liquidadas: %d", totalMonto, totalUnidades),
                    boldFont);
            kpi.setSpacingAfter(12);
            doc.add(kpi);

            PdfPTable table = new PdfPTable(new float[]{1.4f, 2.5f, 1.3f, 0.8f, 2.0f, 1.8f, 1.2f, 1.2f, 1.2f});
            table.setWidthPercentage(100);

            String[] headers = {"Fecha", "Lote Textil", "Material", "Cant.", "Fabricante", "Comprador", "Pedido", "Custodia", "Monto (S/)"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(indigo);
                cell.setPadding(6);
                table.addCell(cell);
            }

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            boolean odd = false;
            for (ReporteVentaItemDto item : items) {
                Color bg = odd ? lightGray : Color.WHITE;
                odd = !odd;
                String[] vals = {
                        item.getFecha() != null ? item.getFecha().format(fmt) : "-",
                        item.getTituloLote(),
                        item.getMaterial(),
                        String.valueOf(item.getCantidad()),
                        item.getFabricante(),
                        item.getComprador(),
                        item.getEstadoPedido(),
                        item.getEstadoCustodia(),
                        String.format("S/ %,.2f", item.getMontoTotal())
                };
                for (String v : vals) {
                    PdfPCell c = new PdfPCell(new Phrase(v != null ? v : "-", cellFont));
                    c.setBackgroundColor(bg);
                    c.setPadding(5);
                    table.addCell(c);
                }
            }

            doc.add(table);
            doc.close();

            auditoriaService.registrarEvento(
                    idFabricante,
                    "tm_pedidos",
                    "EXPORT-PDF",
                    "EXPORT",
                    null,
                    "Exportacion de reporte PDF (" + items.size() + " transacciones)"
            );
            return baos.toByteArray();
        } catch (Exception ex) {
            throw new BadRequestException("Error generando el reporte PDF: " + ex.getMessage());
        }
    }

    private String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
