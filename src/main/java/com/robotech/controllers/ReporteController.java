package com.robotech.controllers;

import com.robotech.services.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Generación de reportes en Excel y PDF")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {

    private final ReportService reportService;

    @Operation(summary = "Generar reporte de ranking en Excel", description = "Genera un reporte Excel con el ranking de un torneo")
    @GetMapping("/torneos/{torneoId}/ranking/excel")
    public ResponseEntity<byte[]> generarReporteRankingExcel(@PathVariable Long torneoId) {
        try {
            byte[] excelFile = reportService.generarReporteRankingExcel(torneoId);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ranking_torneo_" + torneoId + ".xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelFile);
                    
        } catch (IOException e) {
            throw new RuntimeException("Error al generar el reporte Excel: " + e.getMessage(), e);
        }
    }

    @Operation(summary = "Generar reporte de clubs en Excel", description = "Genera un reporte Excel con todos los clubs")
    @GetMapping("/clubes/excel")
    public ResponseEntity<byte[]> generarReporteClubesExcel() {
        try {
            byte[] excelFile = reportService.generarReporteClubesExcel();
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=reporte_clubes.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(excelFile);
                    
        } catch (IOException e) {
            throw new RuntimeException("Error al generar el reporte Excel: " + e.getMessage(), e);
        }
    }

    @Operation(summary = "Endpoint de prueba", description = "Verifica que el servicio de reportes funciona")
    @GetMapping("/test")
    public String test() {
        return "Reportes endpoint funcionando - " + java.time.LocalDateTime.now();
    }
}