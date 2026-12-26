package service;

import dao.CurrenciesDao;
import exceptions.AlreadyExistException;
import exceptions.CurrencyNotFoundException;
import exceptions.IncorrectVariableException;
import model.Currency;

import java.util.List;

public class CurrencyService {
    private final CurrenciesDao currenciesDao;

    public CurrencyService(CurrenciesDao currenciesDao) {
        this.currenciesDao = currenciesDao;
    }

    public List<Currency> getCurrencies() {
        return currenciesDao.getCurrencies();
    }

    public Currency getCurrencyByCode(String currencyCode) {
        if (!currencyCode.matches("[A-Z]{3}")) {
            throw new IncorrectVariableException();
        }
        return currenciesDao.getCurrencyByCode(currencyCode);

    }

    public void putCurrency(Currency currency) {
        try {
            getCurrencyByCode(currency.getCode());
            throw new AlreadyExistException();
        } catch (CurrencyNotFoundException e) {
            currenciesDao.putCurrency(currency);
        }
    }
}
