package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.lerihuira.sisacuy.dao.VentaDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebServlet("/api/ventas")
public class VentaServlet extends HttpServlet {
    private final VentaDAO ventaDAO = new VentaDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            double pesoMin = req.getParameter("pesoMin") != null ? Double.parseDouble(req.getParameter("pesoMin"))
                    : 900.0;
            String linea = req.getParameter("linea");
            resp.getWriter().write(gson.toJson(ventaDAO.listarAptosComerciales(pesoMin, linea)));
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
            String cliente = body.get("cliente").getAsString();
            double precioUnitario = body.get("precioUnitario").getAsDouble();
            JsonArray arr = body.getAsJsonArray("idsAnimales");

            List<Integer> ids = new ArrayList<>();
            arr.forEach(el -> ids.add(el.getAsInt()));

            int idVenta = ventaDAO.registrarVentaYDescontarStock(cliente, ids, precioUnitario);
            res.put("ok", true);
            res.put("idVenta", idVenta);
            res.put("mensaje", "Nota de Venta N° " + idVenta + " emitida y stock descontado.");
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(400);
            res.put("ok", false);
            res.put("error", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }
}