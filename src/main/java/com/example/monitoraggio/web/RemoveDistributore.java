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

@WebServlet(name = "removeDistributoreServlet", value = "/removeDistributore")
public class RemoveDistributore extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        String id = request.getParameter("id");

        if (id == null) {
            out.println("{\"status\":\"error\",\"message\":\"ID mancante\"}");
            return;
        }

        try (Connection connection = DBConnection.getConnection()) {

            PreparedStatement stmt =
                    connection.prepareStatement("DELETE FROM distributori WHERE id=?");
            stmt.setString(1, id);

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                out.println("{\"status\":\"ok\",\"message\":\"Distributore rimosso\"}");
            } else {
                out.println("{\"status\":\"error\",\"message\":\"Distributore non trovato\"}");
            }

        } catch (Exception e) {
            out.println("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}");
        }
    }
}
