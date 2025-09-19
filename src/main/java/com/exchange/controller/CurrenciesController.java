package com.exchange.controller;

import com.exchange.dao.CurrencyDAO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.exchange.validation.InputValidation;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        CurrencyDAO dao = new CurrencyDAO();
        List<Currency> currencies;
        try {
            currencies = dao.getAllCurrencies();
            String json = new Gson().toJson(currencies);
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(json);
        } catch (AccessException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND.getMessage() + "\"}");
        }

    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String name = request.getParameter("name");
        String code = request.getParameter("code");
        String sign = request.getParameter("sign");

        CurrencyDAO dao = new CurrencyDAO();
        InputValidation validation = new InputValidation();
        String validationError;
        if ((validationError = validation.getCurrencyCodeFormError(code)) != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + validationError + "\"}");
        } else if ((validationError = validation.getCurrencyNameFormError(name)) != null) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.getWriter().write("{\"message\": \"" + validationError + "\"}");
        } else if ((validationError = validation.getCurrencySignFormError(sign)) != null) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            response.getWriter().write("{\"message\": \"" + validationError + "\"}");
        } else {
            try {
                Currency currency = new Currency();
                currency.setName(name);
                currency.setCode(code);
                currency.setSign(sign);
                dao.insertCurrency(currency);
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.SUCCESS.getMessage() + "\"}");
            } catch (AccessException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND.getMessage() + "\"}");
            }
        }
    }
}
