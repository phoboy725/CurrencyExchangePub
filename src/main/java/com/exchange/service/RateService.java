package com.exchange.service;

import com.exchange.dao.CurrencyDAO;
import com.exchange.dao.ExchangeRatesDAO;
import com.exchange.dto.ConversionResultDTO;
import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class RateService {

    private final CurrencyDAO currencyDAO;
    private final ExchangeRatesDAO ratesDAO;

    public RateService(CurrencyDAO currencyDAO, ExchangeRatesDAO ratesDAO) {
        this.currencyDAO = currencyDAO;
        this.ratesDAO = ratesDAO;
    }

    public ConversionResultDTO convert(Currency baseCurrency, Currency targetCurrency, Float amount) throws AccessException {
        ConversionResultDTO conversionResult;
        String message = "ok";
        Float convertedAmount = null;
        Float rate;
        Float rateA;
        Float rateB;
        if ((rate = ratesDAO.getRateFromBaseTargetIDs(baseCurrency.getId(), targetCurrency.getId())) != null) {
            convertedAmount = amount * rate;
        } else if ((rate = ratesDAO.getRateFromBaseTargetIDs(targetCurrency.getId(), baseCurrency.getId())) != null) {
            convertedAmount = amount / rate;
        } else if (((rateA = ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode("USD").getId(), baseCurrency.getId())) != null) &&
                    (rateB = ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode("USD").getId(), targetCurrency.getId())) != null) {
            rate = rateB / rateA;
            convertedAmount = amount * rate;
        } else {
            message = ApiServiceMessages.RATE_NOT_FOUND.getMessage(); }
            conversionResult = new ConversionResultDTO(rate, new BigDecimal(Float.toString(convertedAmount)).setScale(2, RoundingMode.HALF_UP).floatValue(), message);
        return conversionResult;
    }
}
