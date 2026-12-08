package com.lerihuira.sisacuy.controller;

import com.google.gson.*;
import com.lerihuira.sisacuy.dao.AnimalDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/animales")
public class AnimalServlet extends HttpServlet {
    private final AnimalDAO animalDAO = new AnimalDAO();
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class,
                    (JsonSerializer<LocalDate>) (src, type, ctx) -> new JsonPrimitive(src.toString()))
            .create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String idPozaParam = req.getParameter("idPoza");
            if (idPozaParam != null && !idPozaParam.isEmpty()) {
                resp.getWriter().write(gson.toJson(animalDAO.listarPorPoza(Integer.parseInt(idPozaParam))));
            } else {
                resp.getWriter().write(gson.toJson(animalDAO.listarActivos()));
            }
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
            String accion = body.get("accion").getAsString();
            int idAnimal = body.get("idAnimal").getAsInt();

            if ("PESAR".equalsIgnoreCase(accion)) {
                double peso = body.get("pesoActual").getAsDouble();
                animalDAO.actualizarPesoManual(idAnimal, peso);
                res.put("ok", true);
                res.put("mensaje", "Peso actualizado a " + peso + " g correctamente.");
            } else if ("MOVER".equalsIgnoreCase(accion)) {
                int idPozaDestino = body.get("idPozaDestino").getAsInt();
                animalDAO.cambiarPoza(idAnimal, idPozaDestino);
                res.put("ok", true);
                res.put("mensaje", "Ejemplar trasladado de poza y stock recalculado.");
            } else {
                throw new IllegalArgumentException("Acción no válida.");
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