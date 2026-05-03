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


@WebServlet(name = "heartbeatDistributoreServlet", value = "/heartbeatDistributore")
public class HeartbeatDistributore extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");

        if (id == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println("{\"status\":\"error\",\"message\":\"ID mancante\"}");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            String sql =
                    "UPDATE distributori " +
                            "SET last_heartbeat = NOW(), stato = 'ATTIVO' " +
                            "WHERE id = ? AND stato <> 'MANUTENZIONE'";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, id);

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                response.setStatus(HttpServletResponse.SC_OK);
                out.println("{\"status\":\"ok\",\"message\":\"Heartbeat ricevuto\",\"id\":\"" + id + "\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                out.println("{\"status\":\"error\",\"message\":\"Distributore non trovato o in manutenzione\"}");
            }

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
