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

@WebServlet(name = "updateDistributoreServlet", value = "/updateDistributore")
public class UpdateDistributore extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");
        String latStr = request.getParameter("lat");
        String lonStr = request.getParameter("lon");
        String stato = request.getParameter("stato");

        if (id == null || latStr == null || lonStr == null || stato == null) {
            out.println("{\"status\":\"error\",\"message\":\"Parametri mancanti\"}");
            return;
        }

        if (!stato.equals("ATTIVO") && !stato.equals("MANUTENZIONE")) {
            out.println("{\"status\":\"error\",\"message\":\"Stato non valido\"}");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            String sql =
                    "UPDATE distributori SET latitudine=?, longitudine=?, stato=? WHERE id=?";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDouble(1, Double.parseDouble(latStr));
            stmt.setDouble(2, Double.parseDouble(lonStr));
            stmt.setString(3, stato);
            stmt.setString(4, id);

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                out.println("{\"status\":\"ok\",\"message\":\"Aggiornato\"}");
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Distributore non trovato\"}");
            }

        } catch (Exception e) {
            out.println("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
