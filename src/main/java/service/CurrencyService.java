package service;

import dao.CurrenciesDao;
import dto.CurrencyResponseDto;
import exceptions.AlreadyExistException;
import exceptions.CurrencyNotFoundException;
import model.Currency;
import util.Validator;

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
        Validator.validateCurrencyCode(currencyCode);
        return currenciesDao.getCurrencyByCode(currencyCode);

    }

    public void putCurrency(Currency currency) {
        try {
            getCurrencyByCode(currency.code());
            throw new AlreadyExistException();
        } catch (CurrencyNotFoundException e) {
            currenciesDao.putCurrency(currency);
        }
    }
}
