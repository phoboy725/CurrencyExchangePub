package com.exchange.controller;

import com.exchange.dao.CurrencyDAO;
import com.exchange.dao.ExchangeRatesDAO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.exchange.model.ExchangeRates;
import com.exchange.validation.InputValidation;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@WebServlet("/exchangeRates/*")
public class ExchangeRatesController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");

        try {
            ExchangeRatesDAO daoRate = new ExchangeRatesDAO();
            List<ExchangeRates> rates = daoRate.getAllRates(); // получить список курсов
            String json = new Gson().toJson(rates); // преобразовать в JSON с помощью Gson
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

        String baseCodeFromForm = request.getParameter("baseCurrencyCode");
        String targetCodeFromForm = request.getParameter("targetCurrencyCode");
        String rateFromForm = request.getParameter("rate"); // проверка на float
        CurrencyDAO daoCurrency = new CurrencyDAO();
        ExchangeRatesDAO daoRate = new ExchangeRatesDAO();
        InputValidation validation = new InputValidation();
        String validationError;

        if (!validation.isCurrencyCodeValid(baseCodeFromForm) || !validation.isCurrencyCodeValid(targetCodeFromForm)) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + ApiServiceMessages.CODE_ERROR.getMessage() + "\"}");
        } else if ((validationError = validation.getCurrencyPairFormError(baseCodeFromForm, targetCodeFromForm)) != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + validationError + "\"}");
        } else if ((validationError = validation.getExchangeRateFormError(rateFromForm)) != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + validationError + "\"}");

        } else {
            try {
                Float rateToDb = new BigDecimal(rateFromForm).setScale(2, RoundingMode.HALF_UP).floatValue();
                Currency baseCurrency = daoCurrency.getCurrencyByCode(baseCodeFromForm);
                Currency targetCurrency = daoCurrency.getCurrencyByCode(targetCodeFromForm);
                daoRate.insertRate(baseCurrency.getId(), targetCurrency.getId(), rateToDb);
                response.setStatus(HttpServletResponse.SC_OK);
            } catch (AccessException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND.getMessage() + "\"}");
            }
        }
    }
}
