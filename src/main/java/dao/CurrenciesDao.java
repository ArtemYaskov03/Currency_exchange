package dao;

import config.DatabaseConfig;
import dto.CurrencyResponseDto;
import exceptions.CurrencyNotFoundException;
import exceptions.DataBaseException;
import model.Currency;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CurrenciesDao {
    public List<CurrencyResponseDto> getCurrencies() {
        String sql = "SELECT Id,Code,FullName,Sign FROM Currencies";
        List<CurrencyResponseDto> allCurrencies = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                allCurrencies.add(currencyMapper(resultSet));
            }
            return allCurrencies;
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    public CurrencyResponseDto getCurrencyById(int currencyId) {
        String sql = "SELECT * FROM Currencies WHERE Id = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, currencyId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return currencyMapper(resultSet);
                }
                throw new CurrencyNotFoundException();
            }

        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    public CurrencyResponseDto getCurrencyByCode(String currencyCode) {
        String sql = "SELECT * FROM Currencies WHERE Code = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, currencyCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return currencyMapper(resultSet);
                } else {
                    throw new CurrencyNotFoundException();
                }
            }

        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    public void putCurrency(Currency currency) {
        String sql = "INSERT INTO Currencies(Code,FullName,Sign) VALUES (?,?,?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, currency.getCode());
            statement.setString(2, currency.getName());
            statement.setString(3, currency.getSign());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }

    }


    private CurrencyResponseDto currencyMapper(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("Id");
        String code = resultSet.getString("Code");
        String fullName = resultSet.getString("FullName");
        String sign = resultSet.getString("Sign");
        return new CurrencyResponseDto(id, code, fullName, sign);
    }


}
