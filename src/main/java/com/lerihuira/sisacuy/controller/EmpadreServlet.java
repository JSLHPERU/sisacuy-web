package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lerihuira.sisacuy.dao.EmpadreDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/empadre")
public class EmpadreServlet extends HttpServlet {
    private final EmpadreDAO empadreDAO = new EmpadreDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> res = new HashMap<>();
        try {
            String macho = req.getParameter("macho");
            String hembra = req.getParameter("hembra");
            boolean consanguineo = empadreDAO.existeConsanguinidad(macho, hembra);
            res.put("consanguineo", consanguineo);
            res.put("mensaje", consanguineo
                    ? "¡Bloqueo Zootécnico Activado! Parentesco directo detectado entre " + macho + " y " + hembra
                    : "Sin Consanguinidad");
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(500);
            res.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> res = new HashMap<>();
        try {
            JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
            int idPoza = body.get("idPoza").getAsInt();
            String areteMacho = body.get("areteMacho").getAsString();
            LocalDate fechaInicio = LocalDate.parse(body.get("fechaInicio").getAsString());

            LocalDate fechaParto = empadreDAO.registrarEmpadre(idPoza, areteMacho, fechaInicio);
            res.put("ok", true);
            res.put("fechaProbableParto", fechaParto.toString());
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(400);
            res.put("ok", false);
            res.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }
}