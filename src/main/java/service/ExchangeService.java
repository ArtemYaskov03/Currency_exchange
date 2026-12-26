package service;

import dao.ExchangeRatesDao;
import exceptions.ExchangeRateNotFoundException;
import exceptions.IncorrectVariableException;
import model.Currency;
import model.ExchangeModel;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExchangeService {
    private final ExchangeRatesDao exchangeRatesDao;

    public ExchangeService(ExchangeRatesDao exchangeRatesDao) {
        this.exchangeRatesDao = exchangeRatesDao;
    }

    public BigDecimal getRate(String baseCurrency, String targetCurrency) {
        try {
            ExchangeRate exchangeRate = exchangeRatesDao.getExchangeRate(baseCurrency, targetCurrency);
            return exchangeRate.getRate();
        } catch (ExchangeRateNotFoundException e) {
            try {
                ExchangeRate exchangeRate = exchangeRatesDao.getExchangeRate(targetCurrency, baseCurrency);
                return new BigDecimal(1).divide(exchangeRate.getRate(), 6, RoundingMode.HALF_UP);
            } catch (ExchangeRateNotFoundException r) {
                try {
                    List<ExchangeRate> allCurseBaseCurrency = new ArrayList<>();//все курсы х/baseCurrency
                    List<ExchangeRate> allCurseTargetCurrency = new ArrayList<>();//все курсы х/targetCurrency
                    for (ExchangeRate exchangeRate : exchangeRatesDao.getExchangeRates()) {
                        if (Objects.equals(exchangeRate.getTargetCurrency().toString(), baseCurrency)) {
                            allCurseBaseCurrency.add(exchangeRate);
                        } else if (Objects.equals(exchangeRate.getTargetCurrency().toString(), targetCurrency)) {
                            allCurseTargetCurrency.add(exchangeRate);
                        }
                    }
                    for (ExchangeRate exchangeRate : allCurseBaseCurrency) {
                        for (ExchangeRate exchangeRate1 : allCurseTargetCurrency) {
                            if (Objects.equals(exchangeRate.getBaseCurrency().toString(), exchangeRate1.getBaseCurrency().toString())) {
                                return exchangeRate1.getRate().divide(exchangeRate.getRate(), 6, RoundingMode.HALF_UP);
                            }
                        }
                    }
                } catch (ExchangeRateNotFoundException re) {
                    throw new ExchangeRateNotFoundException();
                }
            }
        }
        throw new ExchangeRateNotFoundException();
    }

    public BigDecimal getExchange(String baseCurrency, String targetCurrency, BigDecimal amount) {
        if (!baseCurrency.matches("[A-Z]{3}") || !targetCurrency.matches("[A-Z]{3}") || baseCurrency.equals(targetCurrency) || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IncorrectVariableException();
        }
        BigDecimal rate = getRate(baseCurrency, targetCurrency);
        return rate.multiply(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public ExchangeModel CreateExchangeModel(String baseCurrencyCode, String targetCurrencyCode, BigDecimal amount) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode)) {
            throw new IncorrectVariableException();
        }
        Currency baseCurrency = exchangeRatesDao.currenciesDao.getCurrencyByCode(baseCurrencyCode);
        Currency targetCurrency = exchangeRatesDao.currenciesDao.getCurrencyByCode(targetCurrencyCode);
        BigDecimal convertedAmount = getExchange(baseCurrencyCode, targetCurrencyCode, amount);
        BigDecimal rate = getRate(baseCurrencyCode, targetCurrencyCode);
        return new ExchangeModel(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }
}
