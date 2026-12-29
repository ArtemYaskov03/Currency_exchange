package service;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import dto.CurrencyResponseDto;
import dto.ExchangeRateResponseDto;
import dto.ExchangeResponseDto;
import exceptions.ExchangeRateNotFoundException;
import exceptions.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExchangeService {
    private final ExchangeRatesDao exchangeRatesDao;
    private final CurrenciesDao currenciesDao;

    public ExchangeService(ExchangeRatesDao exchangeRatesDao,CurrenciesDao currenciesDao) {
        this.exchangeRatesDao = exchangeRatesDao;
        this.currenciesDao = currenciesDao;
    }

    public BigDecimal getRate(String baseCurrency, String targetCurrency) {
        try {
            ExchangeRateResponseDto exchangeRateResponseDto = exchangeRatesDao.getExchangeRate(baseCurrency, targetCurrency);
            return exchangeRateResponseDto.rate();
        } catch (ExchangeRateNotFoundException e) {
            try {
                ExchangeRateResponseDto exchangeRateResponseDto = exchangeRatesDao.getExchangeRate(targetCurrency, baseCurrency);
                return new BigDecimal(1).divide(exchangeRateResponseDto.rate(), 6, RoundingMode.HALF_UP);
            } catch (ExchangeRateNotFoundException r) {
                try {
                    List<ExchangeRateResponseDto> allCurseBaseCurrency = new ArrayList<>();//все курсы х/baseCurrency
                    List<ExchangeRateResponseDto> allCurseTargetCurrency = new ArrayList<>();//все курсы х/targetCurrency
                    for (ExchangeRateResponseDto exchangeRate : exchangeRatesDao.getExchangeRates()) {
                        if (Objects.equals(exchangeRate.targetCurrency().toString(), baseCurrency)) {
                            allCurseBaseCurrency.add(exchangeRate);
                        } else if (Objects.equals(exchangeRate.targetCurrency().toString(), targetCurrency)) {
                            allCurseTargetCurrency.add(exchangeRate);
                        }
                    }
                    for (ExchangeRateResponseDto exchangeRate : allCurseBaseCurrency) {
                        for (ExchangeRateResponseDto exchangeRate1 : allCurseTargetCurrency) {
                            if (Objects.equals(exchangeRate.baseCurrency().toString(), exchangeRate1.baseCurrency().toString())) {
                                return exchangeRate1.rate().divide(exchangeRate.rate(), 6, RoundingMode.HALF_UP);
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
            throw new ValidationException();
        }
        BigDecimal rate = getRate(baseCurrency, targetCurrency);
        return rate.multiply(amount).setScale(2, RoundingMode.HALF_UP);
    }

    public ExchangeResponseDto CreateExchangeModel(String baseCurrencyCode, String targetCurrencyCode, BigDecimal amount) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode)) {
            throw new ValidationException();
        }
        CurrencyResponseDto baseCurrency = currenciesDao.getCurrencyByCode(baseCurrencyCode);
        CurrencyResponseDto targetCurrency = currenciesDao.getCurrencyByCode(targetCurrencyCode);
        BigDecimal convertedAmount = getExchange(baseCurrencyCode, targetCurrencyCode, amount);
        BigDecimal rate = getRate(baseCurrencyCode, targetCurrencyCode);
        return new ExchangeResponseDto(baseCurrency, targetCurrency, rate, amount, convertedAmount);
    }
}
