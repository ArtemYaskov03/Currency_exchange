package service;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import dto.CurrencyResponseDto;
import dto.ExchangeRateResponseDto;
import exceptions.AlreadyExistException;
import exceptions.ExchangeRateNotFoundException;
import model.Currency;
import model.ExchangeRate;
import util.Validator;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeRateService {
    private final CurrenciesDao currenciesDao;
    private final ExchangeRatesDao exchangeRatesDao;

    public ExchangeRateService(CurrenciesDao currenciesDao, ExchangeRatesDao exchangeRatesDao) {
        this.currenciesDao = currenciesDao;
        this.exchangeRatesDao = exchangeRatesDao;
    }

    public List<ExchangeRateResponseDto> getExchangeRates() {
        return exchangeRatesDao.getExchangeRates();
    }

    public ExchangeRateResponseDto getExchangeRate(String baseCurrencyCode, String targetCurrencyCode) {
        Validator.validateCurrencyPair(baseCurrencyCode, targetCurrencyCode);
        return exchangeRatesDao.getExchangeRate(baseCurrencyCode, targetCurrencyCode);
    }

    public void putExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        Validator.validateCurrencyPair(baseCurrencyCode, targetCurrencyCode);
        Validator.validateRate(rate);
        try {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
            throw new AlreadyExistException();
        } catch (ExchangeRateNotFoundException e) {
            CurrencyResponseDto baseCurrencyDto = currenciesDao.getCurrencyByCode(baseCurrencyCode);
            Currency baseCurrency = new Currency(baseCurrencyDto.code(), baseCurrencyDto.name(), baseCurrencyDto.sign());
            CurrencyResponseDto targetCurrencyDto = currenciesDao.getCurrencyByCode(targetCurrencyCode);
            Currency targetCurrency = new Currency(targetCurrencyDto.code(), targetCurrencyDto.name(), targetCurrencyDto.sign());
            ExchangeRate exchangeRate = new ExchangeRate(baseCurrency, targetCurrency, rate);
            exchangeRatesDao.putExchangeRate(exchangeRate);
        }

    }

    public void alterExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal newRate) {
        Validator.validateCurrencyPair(baseCurrencyCode, targetCurrencyCode);
        Validator.validateRate(newRate);
        getExchangeRate(baseCurrencyCode, targetCurrencyCode);
        exchangeRatesDao.AlterExchangeRate(baseCurrencyCode, targetCurrencyCode, newRate);


    }
}
