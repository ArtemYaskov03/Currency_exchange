package service;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import dto.CurrencyResponseDto;
import dto.ExchangeRateResponseDto;
import exceptions.AlreadyExistException;
import exceptions.ExchangeRateNotFoundException;
import exceptions.ValidationException;
import model.Currency;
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

    public List<ExchangeRateResponseDto> getExchangeRates() {
        return exchangeRatesDao.getExchangeRates();
    }

    public ExchangeRateResponseDto getExchangeRate(String baseCurrencyCode, String targetCurrencyCode) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode)) {
            throw new ValidationException();
        }
        return exchangeRatesDao.getExchangeRate(baseCurrencyCode, targetCurrencyCode);
    }

    public void putExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode) || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException();
        }
        try {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
            throw new AlreadyExistException();
        } catch (ExchangeRateNotFoundException e) {
            CurrencyResponseDto baseCurrencyDto = currenciesDao.getCurrencyByCode(baseCurrencyCode);
            Currency baseCurrency = new Currency(baseCurrencyDto.code(),baseCurrencyDto.name(),baseCurrencyDto.sign());
            CurrencyResponseDto targetCurrencyDto =  currenciesDao.getCurrencyByCode(targetCurrencyCode);
            Currency targetCurrency = new Currency(targetCurrencyDto.code(),targetCurrencyDto.name(),targetCurrencyDto.sign());
            ExchangeRate exchangeRate = new ExchangeRate(baseCurrency,targetCurrency, rate);
            exchangeRatesDao.putExchangeRate(exchangeRate);
        }

    }

    public void AlterExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal newRate) {

        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode) || newRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException();
        } else {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
            exchangeRatesDao.AlterExchangeRate(baseCurrencyCode, targetCurrencyCode, newRate);
        }

    }
}
