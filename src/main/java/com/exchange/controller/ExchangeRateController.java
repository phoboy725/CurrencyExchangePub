package com.exchange.controller;

import com.exchange.dao.CurrencyDAO;
import com.exchange.dao.ExchangeRatesDAO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.ExchangeRates;
import com.exchange.validation.InputValidation;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@WebServlet("/exchangeRate/*")
public class ExchangeRateController extends HttpServlet {

    private ExchangeRatesDAO dao;

    public ExchangeRateController() {
        dao = new ExchangeRatesDAO();
    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException, ServletException {
        if ("PATCH".equalsIgnoreCase(request.getMethod())) {
            doPatch(request, response);
        } else {
            super.service(request, response);
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String pair = request.getPathInfo();
        if (pair.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.RATE_CODES_MISSING.getMessage() + "\"}");
        } else if (pair.length() < 7) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.RATE_NOT_CORRECT.getMessage() + "\"}");
        } else {
            String baseCode = pair.substring(1, 4);
            String targetCode = pair.substring(4, 7);
            CurrencyDAO daoCur = new CurrencyDAO();
            ExchangeRates rate = new ExchangeRates();

            if ((daoCur.getCurrencyByCode(baseCode) == null) || (daoCur.getCurrencyByCode(targetCode) == null) ||
                    dao.getRateFromBaseTargetIDs(daoCur.getCurrencyByCode(baseCode).getId(), daoCur.getCurrencyByCode(targetCode).getId()) == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.RATE_NOT_FOUND.getMessage() + "\"}");
            } else {
                rate.setId(dao.getRateId(daoCur.getCurrencyByCode(baseCode).getId(), daoCur.getCurrencyByCode(targetCode).getId()));
                rate.setBaseCurrency(daoCur.getCurrencyByCode(baseCode));
                rate.setTargetCurrency(daoCur.getCurrencyByCode(targetCode));
                rate.setRate(dao.getRateFromBaseTargetIDs(daoCur.getCurrencyByCode(baseCode).getId(), daoCur.getCurrencyByCode(targetCode).getId()));
                String json = new Gson().toJson(rate); // преобразовать в JSON с помощью Gson
                response.setStatus(HttpServletResponse.SC_OK);
                response.getWriter().write(json);
            }
        }
    }

    protected void doPatch(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String pairFromForm = request.getPathInfo();
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = request.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String rateFromForm = sb.toString().substring(sb.indexOf("=") + 1);
        if (pairFromForm.isEmpty() || rateFromForm.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.FORM_FIELD_ERROR.getMessage() + "\"}");
        } else {
            String baseCode = pairFromForm.substring(1, 4);
            String targetCode = pairFromForm.substring(4, 7);
            InputValidation validation = new InputValidation();
            CurrencyDAO daoCurrency = new CurrencyDAO();
            ExchangeRatesDAO daoRate = new ExchangeRatesDAO();
            String error;

            if (!validation.isCurrencyCodeValid(baseCode) || !validation.isCurrencyCodeValid(targetCode)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.FORM_FIELD_ERROR.getMessage() + "\"}");
            } else if ((error = validation.getExchangeRateFormError(rateFromForm)) != null) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                response.getWriter().write("{\"message\": \"" + error + "\"}");
            } else if (daoRate.getRateFromBaseTargetIDs(daoCurrency.getCurrencyByCode(baseCode).getId(), daoCurrency.getCurrencyByCode(targetCode).getId()) == null) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.RATE_NOT_FOUND.getMessage() + "\"}");
            } else {
                try {
                    Float rate = new BigDecimal(rateFromForm).setScale(2, RoundingMode.HALF_UP).floatValue();
                    daoRate.updateRate(baseCode, targetCode, rate);
                    response.setStatus(HttpServletResponse.SC_OK);

                } catch (AccessException e) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND + "\"}");
                }
            }
        }
    }
}
