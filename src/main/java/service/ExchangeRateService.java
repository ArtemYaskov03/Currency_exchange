package service;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import exceptions.AlreadyExistException;
import exceptions.ExchangeRateNotFoundException;
import exceptions.IncorrectVariableException;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeRateService {
    private final CurrenciesDao currenciesDao;
    private final ExchangeRatesDao exchangeRatesDao;

    public ExchangeRateService(CurrenciesDao currenciesDao, ExchangeRatesDao exchangeRatesDao) {
        this.currenciesDao = currenciesDao;
        this.exchangeRatesDao = exchangeRatesDao;
    }

    public List<ExchangeRate> getExchangeRates() {
        return exchangeRatesDao.getExchangeRates();
    }

    public ExchangeRate getExchangeRate(String baseCurrencyCode, String targetCurrencyCode) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode)) {
            throw new IncorrectVariableException();
        }
        return exchangeRatesDao.getExchangeRate(baseCurrencyCode, targetCurrencyCode);
    }

    public void putExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode) || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IncorrectVariableException();
        }
        try {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
            throw new AlreadyExistException();
        } catch (ExchangeRateNotFoundException e) {
            ExchangeRate exchangeRate = new ExchangeRate(currenciesDao.getCurrencyByCode(baseCurrencyCode), currenciesDao.getCurrencyByCode(targetCurrencyCode), rate);
            exchangeRatesDao.putExchangeRate(exchangeRate);
        }

    }

    public void AlterExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal newRate) {

        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode) || newRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IncorrectVariableException();
        } else {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
            exchangeRatesDao.AlterExchangeRate(baseCurrencyCode, targetCurrencyCode, newRate);
        }

    }
}
