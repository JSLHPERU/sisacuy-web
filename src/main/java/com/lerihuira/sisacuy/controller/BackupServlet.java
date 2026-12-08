package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.lerihuira.sisacuy.dao.BackupDAO;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/backup")
@MultipartConfig(maxFileSize = 1024 * 1024 * 20) // Hasta 20 MB
public class BackupServlet extends HttpServlet {
    private final BackupDAO backupDAO = new BackupDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "backup_sisacuy_" + timestamp + ".sql";
            String scriptSql = backupDAO.generarScriptBackup();

            resp.setContentType("application/sql; charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            resp.getOutputStream().write(scriptSql.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            resp.sendError(500, "Error al generar respaldo SQL: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> res = new HashMap<>();
        try {
            Part filePart = req.getPart("archivoSql");
            if (filePart == null || filePart.getSize() == 0) {
                throw new IllegalArgumentException("Debe seleccionar un archivo de respaldo (.sql) válido.");
            }
            int sentencias = backupDAO.restaurarDesdeStream(filePart.getInputStream());
            res.put("ok", true);
            res.put("mensaje", "Restauración completada con éxito (" + sentencias + " sentencias SQL ejecutadas).");
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(400);
            res.put("ok", false);
            res.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }
}