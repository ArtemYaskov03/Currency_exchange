package dao;

import config.DatabaseConfig;
import dto.CurrencyResponseDto;
import dto.ExchangeRateResponseDto;
import exceptions.DataBaseException;
import exceptions.ExchangeRateNotFoundException;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ExchangeRatesDao {


    public List<ExchangeRateResponseDto> getExchangeRates() {
        String sql = "SELECT" +
                "    er.Id AS ExchangeRateId," +
                "    bc.Id AS BaseCurrencyId," +
                "    bc.Code AS BaseCurrencyCode," +
                "    bc.FullName AS BaseCurrencyName," +
                "    bc.Sign AS BaseCurrencySign," +
                "    tc.Id AS TargetCurrencyId," +
                "    tc.Code AS TargetCurrencyCode," +
                "    tc.FullName AS TargetCurrencyName," +
                "    tc.Sign AS TargetCurrencySign," +
                "    er.Rate" +
                " FROM ExchangeRates er" +
                " JOIN Currencies bc ON er.BaseCurrencyId = bc.Id" +
                " JOIN Currencies tc ON er.TargetCurrencyId = tc.Id";
        List<ExchangeRateResponseDto> exchangeRates = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                exchangeRates.add(exchangeRateResponseMapper(resultSet));
            }
            return exchangeRates;
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    public ExchangeRateResponseDto getExchangeRate(String baseCurrencyCode, String targetCurrencyCode) {
        String sql = "SELECT" +
                "    er.Id AS ExchangeRateId," +
                "    bc.Id AS BaseCurrencyId," +
                "    bc.Code AS BaseCurrencyCode," +
                "    bc.FullName AS BaseCurrencyName," +
                "    bc.Sign AS BaseCurrencySign," +
                "    tc.Id AS TargetCurrencyId," +
                "    tc.Code AS TargetCurrencyCode," +
                "    tc.FullName AS TargetCurrencyName," +
                "    tc.Sign AS TargetCurrencySign," +
                "    er.Rate" +
                " FROM ExchangeRates er" +
                " JOIN Currencies bc ON er.BaseCurrencyId = bc.Id" +
                " JOIN Currencies tc ON er.TargetCurrencyId = tc.Id " +
                " WHERE bc.Code = ? AND tc.Code = ?";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, baseCurrencyCode);
            statement.setString(2, targetCurrencyCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return exchangeRateResponseMapper(resultSet);
                } else {
                    throw new ExchangeRateNotFoundException();
                }
            }
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    public void putExchangeRate(ExchangeRate exchangeRate) {
        String sql = "INSERT INTO ExchangeRates(BaseCurrencyId,TargetCurrencyId,Rate)VALUES((SELECT Id FROM Currencies WHERE Code = ?)," +
                " (SELECT Id FROM Currencies WHERE Code = ?),?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, exchangeRate.getBaseCurrency().code());
            statement.setString(2, exchangeRate.getTargetCurrency().code());
            statement.setBigDecimal(3, exchangeRate.getRate());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);

        }
    }

    public void AlterExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal newRate) {
        String sql = "UPDATE ExchangeRates SET Rate = ? WHERE BaseCurrencyId = (SELECT Id FROM Currencies WHERE Code = ?) " +
                " AND TargetCurrencyId = (SELECT Id FROM Currencies WHERE Code = ?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, newRate);
            statement.setString(2, baseCurrencyCode);
            statement.setString(3, targetCurrencyCode);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataBaseException("Failed to execute SQL query", e);
        }
    }

    private ExchangeRateResponseDto exchangeRateResponseMapper(ResultSet resultSet) throws SQLException {
        CurrencyResponseDto baseCurrency = new CurrencyResponseDto(resultSet.getInt("BaseCurrencyId"),
                resultSet.getString("BaseCurrencyCode"),
                resultSet.getString("BaseCurrencyName"),
                resultSet.getString("BaseCurrencySign"));
        CurrencyResponseDto targetCurrency = new CurrencyResponseDto(resultSet.getInt("TargetCurrencyId"),
                resultSet.getString("TargetCurrencyCode"),
                resultSet.getString("TargetCurrencyName"),
                resultSet.getString("TargetCurrencySign"));
        return new ExchangeRateResponseDto(resultSet.getInt("ExchangeRateId"),
                baseCurrency, targetCurrency,
                resultSet.getBigDecimal("Rate"));

    }
}
