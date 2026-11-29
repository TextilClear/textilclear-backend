package com.textilclear.backend.Service;

import com.textilclear.backend.Dto.ReporteDashboardDto;
import com.textilclear.backend.Dto.ReporteVentaItemDto;

import java.time.LocalDate;
import java.util.List;

public interface ReporteService {
    ReporteDashboardDto obtenerDashboard(String idFabricante);
    List<ReporteVentaItemDto> obtenerVentasPorRango(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante);
    com.textilclear.backend.Dto.PageResponseDto<ReporteVentaItemDto> obtenerVentasPorRangoPaginado(
            LocalDate fechaInicio, LocalDate fechaFin, String idFabricante, int page, int size);
    byte[] exportarVentasCsv(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante);
    byte[] exportarVentasPdf(LocalDate fechaInicio, LocalDate fechaFin, String idFabricante);
}
