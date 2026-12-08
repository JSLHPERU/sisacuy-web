package com.lerihuira.sisacuy.controller;

import com.lerihuira.sisacuy.dao.PozaDAO;
import com.lerihuira.sisacuy.dto.PozaEstadoDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/reportes/excel")
public class ReporteExcelServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition", "attachment; filename=REP001_Rendimiento_Zootecnico_SISACUY.xlsx");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("REP001 - Rendimiento");
            Row header = sheet.createRow(0);
            String[] cols = { "Galpón", "Código Poza", "Etapa", "Stock Vivo", "Aforo Máximo", "Ocupación (%)",
                    "Peso Promedio (g)", "Estado" };
            for (int i = 0; i < cols.length; i++) {
                header.createCell(i).setCellValue(cols[i]);
            }

            List<PozaEstadoDTO> datos = new PozaDAO().listarDashboardPozas(0, "TODAS");
            int rowIdx = 1;
            for (PozaEstadoDTO p : datos) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.getNombreGalpon());
                row.createCell(1).setCellValue(p.getCodigoPoza());
                row.createCell(2).setCellValue(p.getTipoPoza());
                row.createCell(3).setCellValue(p.getStockVivo());
                row.createCell(4).setCellValue(p.getAforoMaximo());
                row.createCell(5).setCellValue(p.getPorcentajeOcupacion());
                row.createCell(6).setCellValue(p.getPesoPromedio());
                row.createCell(7).setCellValue(p.getEstado());
            }
            workbook.write(resp.getOutputStream());
        } catch (Exception e) {
            resp.sendError(500, "Error al generar reporte Excel: " + e.getMessage());
        }
    }
}
