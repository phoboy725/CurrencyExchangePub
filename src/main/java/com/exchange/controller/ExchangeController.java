package com.exchange.controller;

import com.exchange.dao.CurrencyDAO;
import com.exchange.dao.ExchangeRatesDAO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.exchange.service.RateService;
import com.exchange.validation.InputValidation;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;


@WebServlet("/exchange")
public class ExchangeController extends HttpServlet {

    public void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String baseCurrencyCodeFromForm = request.getParameter("from");
        String targetCurrencyCodeFromForm = request.getParameter("to");
        String amountFromForm = request.getParameter("amount");
        CurrencyDAO currencyDAO = new CurrencyDAO();
        ExchangeRatesDAO ratesDAO = new ExchangeRatesDAO();
        Currency baseCurrency = currencyDAO.getCurrencyByCode(baseCurrencyCodeFromForm);
        Currency targetCurrency = currencyDAO.getCurrencyByCode(targetCurrencyCodeFromForm);
        RateService rateService = new RateService(currencyDAO, ratesDAO);
        InputValidation validation = new InputValidation();
        String error;

        if ((error = validation.getConversionFormError(baseCurrencyCodeFromForm, targetCurrencyCodeFromForm)) != null ||
                (error = validation.getExchangeAmountFormError(amountFromForm)) != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"message\": \"" + error + "\"}");
        } else {
            Float amount = Float.parseFloat(amountFromForm);
            try {
                Map<String, Object> responseData = new LinkedHashMap<>();
                responseData.put("baseCurrency", currencyDAO.getCurrencyByCode(baseCurrencyCodeFromForm));
                responseData.put("targetCurrency", currencyDAO.getCurrencyByCode(targetCurrencyCodeFromForm));
                responseData.put("rate", rateService.convert(baseCurrency, targetCurrency, amount).getRate());
                responseData.put("amountFromForm", amount);
                responseData.put("convertedAmount", rateService.convert(baseCurrency, targetCurrency, amount).getConvertedAmount());
                response.setStatus(HttpServletResponse.SC_OK);
                String json = new Gson().toJson(responseData);
                response.getWriter().write(json);

            } catch (AccessException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"message\": \"" + ApiServiceMessages.DB_NOT_RESPOND.getMessage() + "\"}");
            }
        }
    }
}
