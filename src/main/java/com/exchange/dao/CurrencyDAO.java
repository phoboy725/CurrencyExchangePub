package com.exchange.dao;

import com.exchange.enums.ApiServiceMessages;
import com.exchange.exceptions.AccessException;
import com.exchange.model.Currency;
import com.exchange.util.DbUtil;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CurrencyDAO {

    public List<Currency> getAllCurrencies() {
        List<Currency> currencies = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection();
             Statement statement = connection.createStatement()) {
            ResultSet rs = statement.executeQuery("select * from currency");
            while (rs.next()) {
                Currency currency = new Currency();
                currency.setId(rs.getInt("ID"));
                currency.setCode(rs.getString("Code"));
                currency.setName(rs.getString("FullName"));
                currency.setSign(rs.getString("Sign"));
                currencies.add(currency);
            }
            return currencies;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
    }

    public Currency getCurrencyByCode(String code) {
        String sql = "SELECT * from Currency where code = ?";
        Currency currency = null;
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, code);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                currency = new Currency();
                currency.setId(rs.getInt("ID"));
                currency.setCode(rs.getString("Code"));
                currency.setName(rs.getString("FullName"));
                currency.setSign(rs.getString("Sign"));
            }
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
        return currency;
    }

    public Currency getCurrencyByName(String name) {
        String sql = "SELECT * from Currency where fullName = ?";
        Currency currency = null;
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                currency = new Currency();
                currency.setId(rs.getInt("ID"));
                currency.setCode(rs.getString("Code"));
                currency.setName(rs.getString("FullName"));
                currency.setSign(rs.getString("Sign"));
            }
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
        return currency;
    }

    public boolean insertCurrency(Currency currency) {
        String sql = "INSERT INTO Currency (fullname, code, sign) VALUES (?, ?, ?)";
        try (Connection connection = DbUtil.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, currency.getName());
            preparedStatement.setString(2, currency.getCode());
            preparedStatement.setString(3, currency.getSign());
            int rows = preparedStatement.executeUpdate();
            return rows > 0;
        } catch (SQLException | IOException | ClassNotFoundException e) {
            throw new AccessException(ApiServiceMessages.DB_NOT_RESPOND.getMessage(), e);
        }
    }
}
