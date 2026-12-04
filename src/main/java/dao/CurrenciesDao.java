        package dao;

import java.sql.*;

import exceptions.AlreadyExistException;
import exceptions.CurrencyNotFoundException;
import exceptions.IncorrectVariableException;
import exceptions.TableNotFoundException;
import model.Currency;
import tools.DatabaseConfig;

import java.util.ArrayList;
import java.util.List;

        public class CurrenciesDao {
    public List<Currency>getCurrencies(){
        String sql = "SELECT Id,Code,FullName,Sign FROM Currencies";
        List<Currency>allCurrencies = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()){
            while (resultSet.next()){
                allCurrencies.add(currencyMapper(resultSet));
            }
            return allCurrencies;
        }catch (SQLException e){
           throw new TableNotFoundException();
        }
    }

    public Currency getCurrencyById(int currencyId){
        String sql = "SELECT * FROM Currencies WHERE Id = ?";
            try (Connection connection = DatabaseConfig.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            if (currencyId!=0){
                statement.setInt(1,currencyId);
            }else {
                throw new IncorrectVariableException();
            }
            try (ResultSet resultSet = statement.executeQuery()){
                if (resultSet.next()){
                    return currencyMapper(resultSet);
                }throw new CurrencyNotFoundException();
            }

        }catch (SQLException e ){
           throw new TableNotFoundException();
        }
    }

    public Currency getCurrencyByCode(String currencyCode){
        String sql = "SELECT * FROM Currencies WHERE Code = ?";

           try (Connection connection = DatabaseConfig.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)){
               if (currencyCode.length()==3){
                   statement.setString(1,currencyCode);
               }else {
                   throw new IncorrectVariableException();
               }
               try (ResultSet resultSet = statement.executeQuery()){
                   if (resultSet.next()) {
                       return currencyMapper(resultSet);
                   }else {throw new CurrencyNotFoundException();}
               }

           }catch (SQLException e){
              throw new TableNotFoundException();
           }
    }

    public void putCurrency(Currency currency){
        String sql = "INSERT INTO Currencies(Code,FullName,Sign) VALUES (?,?,?)";
          try (Connection connection = DatabaseConfig.getConnection();
               PreparedStatement statement = connection.prepareStatement(sql)){
                  statement.setString(1, currency.getCode());
                  statement.setString(2, currency.getName());
                  statement.setString(3, currency.getSign());
                  try {
                      getCurrencyByCode(currency.getCode());
                      throw new AlreadyExistException();
                  } catch (CurrencyNotFoundException e) {
                      statement.executeUpdate();
                  }
          }catch (SQLException e){
              e.printStackTrace();
              throw new TableNotFoundException();
          }

    }


    private Currency currencyMapper(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("Id");
        String code = resultSet.getString("Code");
        String fullName = resultSet.getString("FullName");
        String sign = resultSet.getString("Sign");
        return new Currency(id, code, fullName, sign);
    }


}
