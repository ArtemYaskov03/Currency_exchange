package service;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import exceptions.*;
import model.Currency;
import model.ExchangeRate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CurrencyExchangeService {
    private final CurrenciesDao currenciesDao;
    private final ExchangeRatesDao exchangeRatesDao;
    public CurrencyExchangeService(){
        this.currenciesDao = new CurrenciesDao();
        this.exchangeRatesDao = new ExchangeRatesDao();
    }
    public List<Currency> getCurrencies(){
       return currenciesDao.getCurrencies();
}
    public Currency getCurrencyByCode(String currencyCode){
        if (!currencyCode.matches("[A-Z]{3}")) {
            throw new IncorrectVariableException();
        }return currenciesDao.getCurrencyByCode(currencyCode);

    }
    public void putCurrency(Currency currency){
        try {
            getCurrencyByCode(currency.getCode());
            throw new AlreadyExistException();
        } catch (CurrencyNotFoundException e) {
        currenciesDao.putCurrency(currency);
        }
    }
    public List<ExchangeRate> getExchangeRates(){
        return exchangeRatesDao.getExchangeRates();
    }
    public ExchangeRate getExchangeRate(String baseCurrencyCode,String targetCurrencyCode){
        if (!baseCurrencyCode.matches("[A-Z]{3}")||!targetCurrencyCode.matches("[A-Z]{3}")||baseCurrencyCode.equals(targetCurrencyCode)){
            throw new IncorrectVariableException();
        }return exchangeRatesDao.getExchangeRate(baseCurrencyCode,targetCurrencyCode);
    }
    public BigDecimal getRate(String baseCurrency,String targetCurrency){
        try {
           ExchangeRate exchangeRate = getExchangeRate(baseCurrency,targetCurrency);
            return exchangeRate.getRate();
        }catch (ExchangeRateNotFoundException e) {
            try {
                ExchangeRate exchangeRate = getExchangeRate(targetCurrency, baseCurrency);
                return new BigDecimal(1).divide(exchangeRate.getRate(), 6, RoundingMode.HALF_UP);
            } catch (ExchangeRateNotFoundException r) {
                try {
                    List<ExchangeRate> asasa = new ArrayList<>();//все курсы х/baseCurrency
                    List<ExchangeRate> asas = new ArrayList<>();//все курсы х/targetCurrency
                    for (ExchangeRate exchangeRate : exchangeRatesDao.getExchangeRates()) {
                        if (Objects.equals(exchangeRate.getTargetCurrency().toString(), baseCurrency)) {
                            asasa.add(exchangeRate);
                        } else if (Objects.equals(exchangeRate.getTargetCurrency().toString(), targetCurrency)) {
                            asas.add(exchangeRate);
                        }
                    }
                    for (ExchangeRate exchangeRate : asasa) {
                        for (ExchangeRate exchangeRate1 : asas) {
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
    public BigDecimal getExchange(String baseCurrency,String targetCurrency,BigDecimal amount){
        if (!baseCurrency.matches("[A-Z]{3}")||!targetCurrency.matches("[A-Z]{3}")||baseCurrency.equals(targetCurrency)||amount.compareTo(BigDecimal.ZERO)<0){
            throw new IncorrectVariableException();
        }
        BigDecimal rate = getRate(baseCurrency,targetCurrency);
        return rate.multiply(amount).setScale(2,RoundingMode.HALF_UP);
    }

    public void putExchangeRate(ExchangeRate exchangeRate){
        try {
            getCurrencyByCode(exchangeRate.getBaseCurrency().getCode());
            getCurrencyByCode(exchangeRate.getTargetCurrency().getCode());
        }catch (RuntimeException e){
            throw new CurrencyNotFoundException();
        }
        try {
            getExchangeRate(exchangeRate.getBaseCurrency().getCode(), exchangeRate.getTargetCurrency().getCode());
            throw new AlreadyExistException();
        } catch (ExchangeRateNotFoundException e) {
            String baseCurrencyCode = exchangeRate.getBaseCurrency().getCode();
            String targetCurrencyCode = exchangeRate.getTargetCurrency().getCode();
            BigDecimal rate = exchangeRate.getRate();
            if (!baseCurrencyCode.matches("[A-Z]{3}")||!targetCurrencyCode.matches("[A-Z]{3}")||baseCurrencyCode.equals(targetCurrencyCode)||rate.compareTo(BigDecimal.ZERO)<0){
                throw new IncorrectVariableException();
            }else { exchangeRatesDao.putExchangeRate(exchangeRate);}

        }

    }
    public void AlterExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal newRate){
        try {
            getExchangeRate(baseCurrencyCode, targetCurrencyCode);
        } catch (RuntimeException e) {
            throw new ExchangeRateNotFoundException();
        }
        if (!baseCurrencyCode.matches("[A-Z]{3}")||!targetCurrencyCode.matches("[A-Z]{3}")||baseCurrencyCode.equals(targetCurrencyCode)||newRate.compareTo(BigDecimal.ZERO)>0) {
            throw new IncorrectVariableException();
        } else {
            exchangeRatesDao.AlterExchangeRate(baseCurrencyCode,targetCurrencyCode,newRate);
        }

    }
}
