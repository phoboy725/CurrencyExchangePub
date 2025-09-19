package com.exchange.controller;

import com.exchange.dao.CurrencyDAO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/currency/*")
public class CurrencyController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        String code = request.getPathInfo().substring(1);
        if (code.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.CURRENCY_CODE_MISSING.getMessage() + "\"}");
        } else {
            try {
                CurrencyDAO dao = new CurrencyDAO();
                Currency result;
                if ((result = dao.getCurrencyByCode(code)) == null) {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    response.getWriter().write("{\"message\": \"" + ApiServiceMessages.CURRENCY_NOT_FOUND.getMessage() + "\"}");
                } else {
                    String json = new Gson().toJson(result);
                    response.setStatus(HttpServletResponse.SC_OK);
                    response.getWriter().write(json);
                }
            } catch (AccessException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND.getMessage() + "\"}");
            }
        }
    }
}
