package com.lerihuira.sisacuy.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lerihuira.sisacuy.dao.UsuarioDAO;
import com.lerihuira.sisacuy.dto.UsuarioDTO;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/auth/login")
public class AuthServlet extends HttpServlet {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        Map<String, Object> res = new HashMap<>();
        try {
            JsonObject body = gson.fromJson(req.getReader(), JsonObject.class);
            String username = body.get("username").getAsString();
            String password = body.get("password").getAsString();
            String rol = body.has("rol") ? body.get("rol").getAsString() : "";

            UsuarioDTO user = usuarioDAO.autenticar(username, password);
            if (user != null) {
                HttpSession session = req.getSession(true);
                session.setAttribute("usuarioActivo", user);
                res.put("ok", true);
                res.put("usuario", user);
            } else {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.put("ok", false);
                res.put("mensaje", "Credenciales o rol incorrectos.");
            }
            resp.getWriter().write(gson.toJson(res));
        } catch (Exception e) {
            resp.setStatus(500);
            res.put("ok", false);
            res.put("mensaje", e.getMessage());
            resp.getWriter().write(gson.toJson(res));
        }
    }
}