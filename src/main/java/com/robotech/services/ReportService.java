package com.robotech.services;

import com.robotech.models.Club;
import com.robotech.models.Participante;
import com.robotech.models.Torneo;
import com.robotech.repositories.ClubRepository;
import com.robotech.repositories.ParticipanteRepository;
import com.robotech.repositories.TorneoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TorneoRepository torneoRepository;
    private final ParticipanteRepository participanteRepository;
    private final ClubRepository clubRepository;
    private final RankingService rankingService;

    public byte[] generarReporteRankingExcel(Long torneoId) throws IOException {
        List<Participante> ranking = rankingService.calcularRankingPorTorneo(torneoId);
        Torneo torneo = torneoRepository.findById(torneoId)
                .orElseThrow(() -> new RuntimeException("Torneo no encontrado"));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Ranking " + torneo.getNombre());

            // Estilos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Posición", "Robot", "Competidor", "Club", "Puntuación", "Partidos Ganados", "Partidos Perdidos", "Partidos Empatados", "Efectividad"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Datos
            int rowNum = 1;
            for (int i = 0; i < ranking.size(); i++) {
                Participante participante = ranking.get(i);
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(i + 1);
                row.createCell(1).setCellValue(participante.getNombreRobot());
                row.createCell(2).setCellValue(participante.getUsuario().getNombre() + " " + participante.getUsuario().getApellido());
                row.createCell(3).setCellValue(participante.getUsuario().getClub() != null ? 
                    participante.getUsuario().getClub().getNombre() : "Sin club");
                row.createCell(4).setCellValue(participante.getPuntuacionTotal());
                row.createCell(5).setCellValue(participante.getPartidosGanados());
                row.createCell(6).setCellValue(participante.getPartidosPerdidos());
                row.createCell(7).setCellValue(participante.getPartidosEmpatados());
                row.createCell(8).setCellValue(String.format("%.2f%%", rankingService.calcularEfectividad(participante)));
            }

            // Autoajustar columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generarReporteClubesExcel() throws IOException {
        List<Club> clubs = clubRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Reporte de Clubs");

            // Estilos
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Encabezados
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Club", "Ciudad", "País", "Dueño", "Miembros", "Descripción"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Datos
            int rowNum = 1;
            for (Club club : clubs) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(club.getNombre());
                row.createCell(1).setCellValue(club.getCiudad());
                row.createCell(2).setCellValue(club.getPais());
                row.createCell(3).setCellValue(club.getOwner() != null ? 
                    club.getOwner().getNombre() + " " + club.getOwner().getApellido() : "Sin dueño");
                row.createCell(4).setCellValue(club.getMiembros() != null ? club.getMiembros().size() : 0);
                row.createCell(5).setCellValue(club.getDescripcion());
            }

            // Autoajustar columnas
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}