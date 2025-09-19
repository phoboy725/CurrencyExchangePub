package com.exchange.validation;

import com.exchange.dao.CurrencyDAO;
import com.exchange.dao.ExchangeRatesDAO;
import com.exchange.enums.ApiServiceMessages;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public class InputValidation {

    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z]{3}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\sa-zA-Z]{1,30}$");
    private static final Pattern SIGN_PATTERN = Pattern.compile("^[\\p{Sc}a-zA-Z]{1,2}$");
    private static final Set<String> dictionary = new HashSet<>(Arrays.asList("HUI", "XUI", "XUN", "GAY", "PID", "FAG", "XUY", "XYN", "XYI", "SEX"));

    private boolean isNullEmpty(String string) {
        return (string == null || string.trim().isEmpty());
    }

    public boolean isCurrencyCodeValid(String code) {
        if (isNullEmpty(code) || !CODE_PATTERN.matcher(code).matches()) {return false;}
        else return true;
    }

    public String getCurrencyCodeFormError(String code) {
        String error = null;
        CurrencyDAO currencyDAO = new CurrencyDAO();
        if (isNullEmpty(code)) {error = ApiServiceMessages.CODE_FIELD_EMPTY.getMessage();}
        else if (!CODE_PATTERN.matcher(code).matches()) {error = ApiServiceMessages.CODE_ERROR.getMessage();}
        else if (currencyDAO.getCurrencyByCode(code) != null) {error = ApiServiceMessages.CURRENCY_CODE_ALREADY_EXIST.getMessage();}
        else if (dictionary.contains(code)) {error = "А хуй тебе";}
        return error;
        }

    public String getCurrencyNameFormError(String name) {
        String error = null;
        CurrencyDAO currencyDAO = new CurrencyDAO();
        if (isNullEmpty(name)) {error = ApiServiceMessages.NAME_FIELD_EMPTY.getMessage();}
        else if (!NAME_PATTERN.matcher(name).matches()) {error = ApiServiceMessages.NAME_ERROR.getMessage();}
        else if (currencyDAO.getCurrencyByName(name) != null) {error = ApiServiceMessages.CURRENCY_NAME_ALREADY_EXIST.getMessage();}
        return error;
    }

    public String getCurrencySignFormError(String sign) {
        String error = null;
        if (isNullEmpty(sign)) {error = ApiServiceMessages.SIGN_FIELD_EMPTY.getMessage();}
        else if (!SIGN_PATTERN.matcher(sign).matches()) {error = ApiServiceMessages.SIGN_ERROR.getMessage();}
        return error;
    }

    public String getCurrencyPairFormError(String baseCurrencyCode, String targetCurrencyCode) {
        CurrencyDAO currencyDAO = new CurrencyDAO();
        ExchangeRatesDAO ratesDAO = new ExchangeRatesDAO();
        if (isNullEmpty(baseCurrencyCode) || isNullEmpty(targetCurrencyCode)) {return ApiServiceMessages.CODE_FIELD_EMPTY.getMessage();}
        if (baseCurrencyCode.equalsIgnoreCase(targetCurrencyCode)) {return ApiServiceMessages.CURRENCY_CODE_DUPLICATE.getMessage();}
        if (!CODE_PATTERN.matcher(baseCurrencyCode).matches() || !CODE_PATTERN.matcher(targetCurrencyCode).matches()) {
            return ApiServiceMessages.CODE_ERROR.getMessage();}
        if (ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode(baseCurrencyCode).getId(),
                currencyDAO.getCurrencyByCode(targetCurrencyCode).getId()) != null) {
            return ApiServiceMessages.RATE_ALREADY_EXIST.getMessage();}
        return null;
    }

    public String getConversionFormError(String baseCurrencyCode, String targetCurrencyCode) {
        CurrencyDAO currencyDAO = new CurrencyDAO();
        ExchangeRatesDAO ratesDAO = new ExchangeRatesDAO();
        if (isNullEmpty(baseCurrencyCode) || isNullEmpty(targetCurrencyCode)) {return ApiServiceMessages.CODE_FIELD_EMPTY.getMessage();}
        if (baseCurrencyCode.equalsIgnoreCase(targetCurrencyCode)) {return ApiServiceMessages.CURRENCY_CODE_DUPLICATE.getMessage();}
        if (ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode(baseCurrencyCode).getId(), currencyDAO.getCurrencyByCode(targetCurrencyCode).getId()) == null &&
            ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode(targetCurrencyCode).getId(), currencyDAO.getCurrencyByCode(baseCurrencyCode).getId()) == null &&
                (ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode("USD").getId(), currencyDAO.getCurrencyByCode(targetCurrencyCode).getId()) == null ||
                        ratesDAO.getRateFromBaseTargetIDs(currencyDAO.getCurrencyByCode("USD").getId(), currencyDAO.getCurrencyByCode(baseCurrencyCode).getId()) == null)){
            return ApiServiceMessages.RATE_NOT_FOUND.getMessage();}
        return null;
    }

    public String getExchangeRateFormError(String rate) {
        String error = null;
        if (isNullEmpty(rate)) {error = ApiServiceMessages.RATE_FIELD_EMPTY.getMessage();}
        try {
            Float rateNumberFormatCheck = Float.parseFloat(rate);
            if (rateNumberFormatCheck <= 0 || rateNumberFormatCheck > 1000000 ) {return ApiServiceMessages.RATE_RANGE_ERROR.getMessage();}
        } catch (NumberFormatException e) {
            return ApiServiceMessages.RATE_NUMBER_FORMAT_ERROR.getMessage();
        }
        return error;
    }

    public String getExchangeAmountFormError(String amount) {
        String error = null;
        if (isNullEmpty(amount)) {error = ApiServiceMessages.AMOUNT_FIELD_EMPTY.getMessage();}
        else {
            try {
                Float amountFloatCheck = Float.parseFloat(amount);
                if (amountFloatCheck <= 0 || amountFloatCheck > 1e12f) {
                    return ApiServiceMessages.AMOUNT_RANGE_ERROR.getMessage();
                }
            } catch (NumberFormatException e) {
                return ApiServiceMessages.AMOUNT_NUMBER_FORMAT_ERROR.getMessage();
            }
        }
        return error;
    }
}
