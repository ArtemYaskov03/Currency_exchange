package service;

import dao.CurrenciesDao;
import dto.CurrencyResponseDto;
import exceptions.AlreadyExistException;
import exceptions.CurrencyNotFoundException;
import exceptions.ValidationException;
import model.Currency;

import java.util.List;

public class CurrencyService {
    private final CurrenciesDao currenciesDao;

    public CurrencyService(CurrenciesDao currenciesDao) {
        this.currenciesDao = currenciesDao;
    }

    public List<CurrencyResponseDto> getCurrencies() {
        return currenciesDao.getCurrencies();
    }

    public CurrencyResponseDto getCurrencyByCode(String currencyCode) {
        if (!currencyCode.matches("[A-Z]{3}")) {
            throw new ValidationException();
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
