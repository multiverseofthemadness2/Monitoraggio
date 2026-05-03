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
import java.sql.ResultSet;

@WebServlet(name = "listDistributoriServlet", value = "/listDistributori")
public class ListDistributori extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try (Connection connection = DBConnection.getConnection()) {

            // Marca come GUASTI i distributori senza heartbeat da 3 minuti
            String updateGuasti =
                    "UPDATE distributori " +
                            "SET stato = 'GUASTO' " +
                            "WHERE stato <> 'MANUTENZIONE' " +
                            "AND last_heartbeat IS NOT NULL " +
                            "AND last_heartbeat < (NOW() - INTERVAL 3 MINUTE)";

            PreparedStatement updateStmt = connection.prepareStatement(updateGuasti);
            updateStmt.executeUpdate();

            String query = "SELECT id, latitudine, longitudine, stato, last_heartbeat FROM distributori";
            PreparedStatement stmt = connection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            out.println("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) out.println(",");
                first = false;

                out.println("{");
                out.println("  \"id\": \"" + rs.getString("id") + "\",");
                out.println("  \"latitudine\": " + rs.getDouble("latitudine") + ",");
                out.println("  \"longitudine\": " + rs.getDouble("longitudine") + ",");
                out.println("  \"stato\": \"" + rs.getString("stato") + "\",");
                out.println("  \"lastHeartbeat\": \"" + rs.getString("last_heartbeat") + "\"");
                out.println("}");
            }

            out.println("]");

        } catch (Exception e) {
            out.println("[{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}]");
        }
    }
}
