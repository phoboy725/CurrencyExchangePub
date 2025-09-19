package com.exchange.dao;

import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.exchange.model.ExchangeRates;
import com.exchange.util.DbUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDAO {

    public List<ExchangeRates> getAllRates() {
        List<ExchangeRates> rates = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             Statement statement = connection.createStatement();) {
            String sql = "SELECT " +
                    "ER.id AS er_id, " +
                    "ER.rate, " +
                    "BC.id AS bc_id, BC.fullname AS bc_name, BC.code AS bc_code, BC.sign AS bc_sign, " +
                    "TC.id AS tc_id, TC.fullname AS tc_name, TC.code AS tc_code, TC.sign AS tc_sign " +
                    "FROM ExchangeRates ER " +
                    "JOIN Currency BC ON ER.baseCurrencyId = BC.id " +
                    "JOIN Currency TC ON ER.targetCurrencyId = TC.id";


            ResultSet rs = statement.executeQuery(sql);

            while (rs.next()) {
                ExchangeRates rate = new ExchangeRates();
                rate.setId(rs.getInt("er_id"));


                Currency baseCurrency = new Currency();
                baseCurrency.setId(rs.getInt("bc_id"));
                baseCurrency.setName(rs.getString("bc_name"));
                baseCurrency.setCode(rs.getString("bc_code"));
                baseCurrency.setSign(rs.getString("bc_sign"));

                Currency targetCurrency = new Currency();
                targetCurrency.setId(rs.getInt("tc_id"));
                targetCurrency.setName(rs.getString("tc_name"));
                targetCurrency.setCode(rs.getString("tc_code"));
                targetCurrency.setSign(rs.getString("tc_sign"));

                rate.setBaseCurrency(baseCurrency);
                rate.setTargetCurrency(targetCurrency);

                rate.setRate(rs.getFloat("rate"));
                rates.add(rate);

            }
        } catch (SQLException | IOException | ClassNotFoundException e ) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
        return rates;
    }

    public Integer getRateId(int baseId, int targetId) {
        int rateId = 0;
        String sql = "SELECT ID FROM ExchangeRates WHERE BaseCurrencyID = ? AND TargetCurrencyID = ?";
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, baseId);
            preparedStatement.setInt(2, targetId);
            ResultSet rs = preparedStatement.executeQuery();
            while (rs.next()) {
                rateId = rs.getInt(1);
            }
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
        return rateId;
    }

    public Float getRateFromBaseTargetIDs(int baseId, int targetId) {
        Float rate = null;
        String sql = "SELECT Rate FROM ExchangeRates WHERE BaseCurrencyID = ? AND TargetCurrencyID = ?";
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, baseId);
            preparedStatement.setInt(2, targetId);
            ResultSet rs = preparedStatement.executeQuery();
            if (rs.next()) {
                rate = rs.getFloat(1);
                BigDecimal roundedRate = new BigDecimal(rate);
                rate = roundedRate.floatValue();
            }
            return rate;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
    }


    public boolean insertRate(int bc_id, int tc_id, float rate) {
        String sql = "INSERT INTO ExchangeRates (BaseCurrencyID, TargetCurrencyID, Rate) VALUES (?, ?, ?)";
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, bc_id);
            preparedStatement.setInt(2, tc_id);
            preparedStatement.setFloat(3, rate);
            int rows = preparedStatement.executeUpdate();
            return rows > 0;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
    }

    public boolean updateRate(String baseCode, String targetCode, Float rate) {
        String sql = "UPDATE ExchangeRates SET rate = ? WHERE BaseCurrencyID = ? AND TargetCurrencyID = ?";
        CurrencyDAO currencyDAO = new CurrencyDAO();
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setFloat(1, rate);
            preparedStatement.setInt(2, currencyDAO.getCurrencyByCode(baseCode).getId());
            preparedStatement.setInt(3, currencyDAO.getCurrencyByCode(targetCode).getId());

            int rows = preparedStatement.executeUpdate();
            return rows > 0;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
    }
}
