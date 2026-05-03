package com.example.monitoraggio.web;

import com.example.monitoraggio.repository.DBConnection;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet(name = "addDistributoreServlet", value = "/addDistributore")
public class AddDistributore extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");
        String latStr = request.getParameter("lat");
        String lonStr = request.getParameter("lon");

        if (id == null || latStr == null || lonStr == null) {
            out.println("{\"status\":\"error\",\"message\":\"Parametri mancanti\"}");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            double lat = Double.parseDouble(latStr);
            double lon = Double.parseDouble(lonStr);

            String sql =
                    "INSERT INTO distributori (id, latitudine, longitudine, stato, last_heartbeat) " +
                            "VALUES (?, ?, ?, 'ATTIVO', NULL)";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, id);
            stmt.setDouble(2, lat);
            stmt.setDouble(3, lon);
            stmt.executeUpdate();

            out.println("{\"status\":\"ok\",\"id\":\"" + id + "\"}");

        } catch (Exception e) {
            out.println("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
