package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.lerihuira.sisacuy.dao.PozaDAO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/api/pozas")
public class PozaServlet extends HttpServlet {
    private final PozaDAO pozaDAO = new PozaDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try {
            String galponParam = req.getParameter("galpon");
            String etapaParam = req.getParameter("etapa");
            Integer idGalpon = (galponParam != null && !galponParam.isEmpty()) ? Integer.parseInt(galponParam) : 0;
            resp.getWriter().write(gson.toJson(pozaDAO.listarDashboardPozas(idGalpon, etapaParam)));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}