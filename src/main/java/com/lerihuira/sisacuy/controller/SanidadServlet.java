package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lerihuira.sisacuy.dao.SanidadDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/campo")
public class SanidadServlet extends HttpServlet {
    private final SanidadDAO sanidadDAO = new SanidadDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            resp.getWriter().write(gson.toJson(sanidadDAO.listarHistorialSanitario()));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> res = new HashMap<>();
        try {
            JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
            String tipoEvento = body.get("tipoEvento").getAsString();

            if ("PARTO".equalsIgnoreCase(tipoEvento)) {
                int idPoza = body.get("idPoza").getAsInt();
                String linea = body.get("lineaGenetica").getAsString();
                int vivos = body.get("nacidosVivos").getAsInt();
                int muertos = body.get("nacidosMuertos").getAsInt();
                LocalDate destete = sanidadDAO.registrarParto(idPoza, linea, vivos, muertos);
                res.put("ok", true);
                res.put("mensaje", "Parto registrado. Destete programado: " + destete);
            } else {
                String codigoArete = body.get("codigoArete").getAsString();
                String diag = body.get("diagnostico").getAsString();
                String trat = body.get("tratamiento").getAsString();
                boolean mortalidad = body.has("esMortalidad") && body.get("esMortalidad").getAsBoolean();
                boolean darAlta = body.has("darAlta") && body.get("darAlta").getAsBoolean();
                sanidadDAO.registrarEventoSanitario(codigoArete, diag, trat, mortalidad, darAlta);
                res.put("ok", true);
                res.put("mensaje", mortalidad ? "Baja por mortalidad registrada y descontada de poza."
                        : (darAlta ? "Alta médica registrada. Ejemplar reintegrado."
                                : "Ejemplar aislado en Poza Enfermería."));
            }
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(400);
            res.put("ok", false);
            res.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }
}