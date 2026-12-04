package dao;

import exceptions.*;
import model.Currency;
import model.ExchangeRate;
import tools.DatabaseConfig;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExchangeRatesDao {
    CurrenciesDao currenciesDao = new CurrenciesDao();
    public List<ExchangeRate> getExchangeRates(){
        String sql = "SELECT Id,BaseCurrencyId,TargetCurrencyId,Rate FROM ExchangeRates";
        List<ExchangeRate>exchangeRates=new ArrayList<>();

            try (Connection connection = DatabaseConfig.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet resultSet = statement.executeQuery()){
            while (resultSet.next()){
                exchangeRates.add(exchangeRateMapper(resultSet));
            }
            return exchangeRates;
        }catch (SQLException e){
            throw new TableNotFoundException();
        }
    }

    public ExchangeRate getExchangeRate(String baseCurrencyCode,String targetCurrencyCode){
        String sql = "SELECT * FROM ExchangeRates WHERE BaseCurrencyId = ? AND TargetCurrencyId = ? ";
            try (Connection connection = DatabaseConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
                  try {
                      int baseCurrencyId = currenciesDao.getCurrencyByCode(baseCurrencyCode).getId();
                      int targetCurrencyId = currenciesDao.getCurrencyByCode(targetCurrencyCode).getId();
                      statement.setInt(1, baseCurrencyId);
                      statement.setInt(2, targetCurrencyId);
                  }catch (CurrencyNotFoundException e){
                      e.printStackTrace();
                      throw new CurrencyNotFoundException();
                  }

                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        return exchangeRateMapper(resultSet);
                    } else {
                       throw new ExchangeRateNotFoundException();
                    }
            }
        }catch (SQLException e){
         throw new TableNotFoundException();
        }
    }

    public void putExchangeRate(ExchangeRate exchangeRate) {
        String sql = "INSERT INTO ExchangeRates(BaseCurrencyId,TargetCurrencyId,Rate)VALUES(?,?,?)";
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, exchangeRate.getBaseCurrency().getId());
            statement.setInt(2, exchangeRate.getTargetCurrency().getId());
            statement.setBigDecimal(3, exchangeRate.getRate());
          try {
              currenciesDao.getCurrencyByCode(exchangeRate.getBaseCurrency().getCode());
              currenciesDao.getCurrencyByCode(exchangeRate.getTargetCurrency().getCode());
          }catch (RuntimeException e){
              throw new CurrencyNotFoundException();
          }
                try {
                    getExchangeRate(exchangeRate.getBaseCurrency().getCode(), exchangeRate.getTargetCurrency().getCode());
                    throw new AlreadyExistException();
                } catch (ExchangeRateNotFoundException e) {
                    statement.executeUpdate();
                }
        }catch (SQLException e){
           throw new TableNotFoundException();

        }
    }

    public void AlterExchangeRate(String baseCurrencyCode,String targetCurrencyCode,BigDecimal newRate){
        String sql = "UPDATE ExchangeRates SET Rate = ? WHERE BaseCurrencyId = ? AND TargetCurrencyId = ?";
            try(Connection connection = DatabaseConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
                try {
                    getExchangeRate(baseCurrencyCode, targetCurrencyCode);

                } catch (RuntimeException e) {
                    e.printStackTrace();
                    throw new ExchangeRateNotFoundException();
                }
                if (baseCurrencyCode.length()==3&&targetCurrencyCode.length()==3) {
                    statement.setBigDecimal(1, newRate);
                    statement.setInt(2, currenciesDao.getCurrencyByCode(baseCurrencyCode).getId());
                    statement.setInt(3, currenciesDao.getCurrencyByCode(targetCurrencyCode).getId());
                    statement.executeUpdate();
                } else {
                    throw new IncorrectVariableException();
                }


        }catch (SQLException e){
                e.printStackTrace();
            throw new TableNotFoundException();
        }
    }

    private ExchangeRate exchangeRateMapper(ResultSet resultSet) throws SQLException {
        int exchangeRateId = resultSet.getInt("Id");
        int baseCurrencyId = resultSet.getInt("BaseCurrencyId");
        int targetCurrencyId = resultSet.getInt("TargetCurrencyId");
        Currency baseCurrency = currenciesDao.getCurrencyById(baseCurrencyId);
        Currency targetCurrency = currenciesDao.getCurrencyById(targetCurrencyId);
        BigDecimal rate = resultSet.getBigDecimal("Rate");
        return new ExchangeRate(exchangeRateId,baseCurrency,targetCurrency,rate);
    }
}
